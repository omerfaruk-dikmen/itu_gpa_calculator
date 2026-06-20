import os
import requests
from requests.adapters import HTTPAdapter
from urllib3.util.retry import Retry
import urllib.parse
import json

# Configurations
def required_env(name):
    value = os.environ.get(name, "").strip()
    if not value:
        raise RuntimeError(f"{name} environment variable is required")
    return value


SUPABASE_URL = required_env("SUPABASE_URL")
SECRET_KEY = required_env("SUPABASE_SECRET_KEY")
API_URL = f"{SUPABASE_URL.rstrip('/')}/rest/v1"

HEADERS = {
    "apikey": SECRET_KEY,
    "Authorization": f"Bearer {SECRET_KEY}",
    "Content-Type": "application/json",
    "Prefer": "return=representation"
}

# Paths
DATA_DIR = os.path.join(os.path.dirname(__file__), "data")
PROGRAMME_CODES_PATH = os.path.join(DATA_DIR, "programme_codes.psv")
COURSES_PATH = os.path.join(DATA_DIR, "courses.psv")
COURSE_PLANS_PATH = os.path.join(DATA_DIR, "course_plans.txt")

session = requests.Session()
retry = Retry(connect=5, backoff_factor=0.5)
adapter = HTTPAdapter(max_retries=retry)
session.mount('http://', adapter)
session.mount('https://', adapter)

def main():
    # 1. Load programmes
    print("Loading programme codes...")
    programme_map = {} # name -> {code, faculty}
    if os.path.exists(PROGRAMME_CODES_PATH):
        with open(PROGRAMME_CODES_PATH, "r", encoding="utf-8") as f:
            for line in f:
                parts = line.strip().split('|')
                if len(parts) >= 3:
                    code = parts[0].strip()
                    name = parts[1].strip()
                    faculty = parts[2].strip()
                    programme_map[name] = {"code": code, "faculty": faculty}
    
    # 2. Load courses
    print("Loading course details...")
    course_map = {} # code -> {name, credit, ects}
    if os.path.exists(COURSES_PATH):
        with open(COURSES_PATH, "r", encoding="utf-8") as f:
            for line in f:
                parts = line.strip().split('|')
                if len(parts) >= 5:
                    code = parts[0].strip()
                    name = parts[1].strip()
                    try:
                        credit = float(parts[3].strip())
                    except:
                        credit = 0.0
                    try:
                        ects = float(parts[4].strip())
                    except:
                        ects = 0.0
                    course_map[code] = {"name": name, "credit": credit, "ects": ects}

    print(f"Loaded {len(course_map)} courses.")
    print("Parsing and uploading course plans...")
    
    current_faculty = None
    current_program_name = None
    current_program_id = None
    
    def get_or_create_program(prog_name, fac_name):
        prog_info = programme_map.get(prog_name, {"code": None, "faculty": fac_name})
        code = prog_info.get("code")
        
        # Check if exists
        query = f"?name=eq.{urllib.parse.quote(prog_name)}"
        res = session.get(f"{API_URL}/programs{query}", headers=HEADERS)
        if res.status_code == 200 and len(res.json()) > 0:
            return res.json()[0]["id"]
        
        # Create
        data = {
            "name": prog_name,
            "faculty_name": fac_name,
            "code": code
        }
        res = session.post(f"{API_URL}/programs", headers=HEADERS, json=data)
        if res.status_code in [200, 201] and len(res.json()) > 0:
            return res.json()[0]["id"]
        else:
            print(f"Error creating program {prog_name}: {res.text}")
            return None

    def get_or_create_plan(prog_id, plan_name):
        query = f"?program_id=eq.{prog_id}&name=eq.{urllib.parse.quote(plan_name)}"
        res = session.get(f"{API_URL}/plans{query}", headers=HEADERS)
        if res.status_code == 200 and len(res.json()) > 0:
            return res.json()[0]["id"], True # Exists
        
        # Create
        data = {
            "program_id": prog_id,
            "name": plan_name
        }
        res = session.post(f"{API_URL}/plans", headers=HEADERS, json=data)
        if res.status_code in [200, 201] and len(res.json()) > 0:
            return res.json()[0]["id"], False
        else:
            print(f"Error creating plan {plan_name}: {res.text}")
            return None, False

    def insert_plan_courses(plan_id, courses_list):
        if not courses_list: return
        res = session.post(f"{API_URL}/plan_courses", headers=HEADERS, json=courses_list)
        if res.status_code not in [200, 201]:
            print(f"Error inserting plan courses: {res.text}")

    with open(COURSE_PLANS_PATH, "r", encoding="utf-8") as f:
        current_plan_id = None
        current_plan_existed = False
        current_semester = 0
        current_plan_courses_to_insert = []
        
        for line in f:
            line = line.strip()
            if not line:
                continue
                
            if line.startswith("### "):
                # Commit previous plan courses if any
                if current_plan_courses_to_insert and not current_plan_existed:
                    insert_plan_courses(current_plan_id, current_plan_courses_to_insert)
                current_plan_courses_to_insert = []
                    
                plan_name = line[4:].strip()
                current_semester = 0
                if current_program_id:
                    current_plan_id, current_plan_existed = get_or_create_plan(current_program_id, plan_name)
                    print(f"  Plan: {plan_name} (ID: {current_plan_id}, Existed: {current_plan_existed})")
                    if current_plan_existed:
                        # If the plan already exists, we skip parsing courses for it to avoid duplication.
                        pass
                    
            elif line.startswith("## "):
                current_program_name = line[3:].strip()
                current_program_id = get_or_create_program(current_program_name, current_faculty)
                print(f"Program: {current_program_name} (ID: {current_program_id})")
                
            elif line.startswith("# "):
                current_faculty = line[2:].strip()
                print(f"\nFaculty: {current_faculty}")
                
            else:
                # Semester courses
                if not current_plan_id or current_plan_existed:
                    continue
                
                current_semester += 1
                course_tokens = line.split("=")
                position = 1
                for token in course_tokens:
                    token = token.strip()
                    if not token: continue
                    
                    course_code = None
                    course_name = ""
                    credit = 0.0
                    ects = 0.0
                    
                    if token.startswith("[") and token.endswith("]"):
                        # It's an elective group. E.g., [MT Elective I*(CourseA|CourseB)]
                        inner = token[1:-1]
                        parts = inner.split("*")
                        course_name = parts[0].strip()
                        course_code = None
                        
                        # Find credit from the first option
                        if len(parts) > 1:
                            options_str = parts[1]
                            options_str = options_str.strip("()")
                            first_option = options_str.split("|")[0].strip()
                            if first_option in course_map:
                                credit = course_map[first_option]["credit"]
                                ects = course_map[first_option]["ects"]
                    else:
                        # Normal course
                        course_code = token
                        if course_code in course_map:
                            course_name = course_map[course_code]["name"]
                            credit = course_map[course_code]["credit"]
                            ects = course_map[course_code]["ects"]
                        else:
                            course_name = "Unknown Course"
                            
                    current_plan_courses_to_insert.append({
                        "plan_id": current_plan_id,
                        "semester": current_semester,
                        "position": position,
                        "code": course_code,
                        "name": course_name,
                        "credit": credit,
                        "ects": ects if ects else None
                    })
                    position += 1

        # Insert remaining
        if current_plan_courses_to_insert and not current_plan_existed:
            insert_plan_courses(current_plan_id, current_plan_courses_to_insert)

    print("\nImport completed!")

if __name__ == "__main__":
    main()
