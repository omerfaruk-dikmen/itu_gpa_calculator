package com.example.itu_gpa_app.domain

import com.example.itu_gpa_app.data.model.PlanCourse

object GpaCalculator {
    val gradePoints = linkedMapOf(
        "AA" to 4.00,
        "BA+" to 3.75,
        "BA" to 3.50,
        "BB+" to 3.25,
        "BB" to 3.00,
        "CB+" to 2.75,
        "CB" to 2.50,
        "CC+" to 2.25,
        "CC" to 2.00,
        "DC+" to 1.75,
        "DC" to 1.50,
        "DD+" to 1.25,
        "DD" to 1.00,
        "FD+" to 0.75,
        "FD" to 0.50,
        "FF" to 0.00
    )

    fun calculate(courses: List<PlanCourse>, grades: Map<Long, String>): Double? {
        val graded = courses.mapNotNull { course ->
            val point = grades[course.id]?.let(gradePoints::get) ?: return@mapNotNull null
            course.credit to point
        }.filter { (credit, _) -> credit > 0.0 }

        val credits = graded.sumOf { it.first }
        if (credits == 0.0) return null
        return graded.sumOf { (credit, point) -> credit * point } / credits
    }

    fun gradedCredits(courses: List<PlanCourse>, grades: Map<Long, String>): Double =
        courses.filter { grades.containsKey(it.id) }.sumOf { it.credit }
}
