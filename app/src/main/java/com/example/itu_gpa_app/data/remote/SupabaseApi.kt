package com.example.itu_gpa_app.data.remote

import com.example.itu_gpa_app.data.model.AuthResponse
import com.example.itu_gpa_app.data.model.EmailPasswordRequest
import com.example.itu_gpa_app.data.model.Plan
import com.example.itu_gpa_app.data.model.PlanCourse
import com.example.itu_gpa_app.data.model.Program
import com.example.itu_gpa_app.data.model.RefreshTokenRequest
import com.example.itu_gpa_app.data.model.UserGrade
import com.example.itu_gpa_app.data.model.UserProfile
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApi {
    @POST("auth/v1/signup")
    suspend fun signUp(@Body request: EmailPasswordRequest): Response<AuthResponse>

    @POST("auth/v1/token")
    suspend fun signIn(
        @Query("grant_type") grantType: String = "password",
        @Body request: EmailPasswordRequest
    ): Response<AuthResponse>

    @POST("auth/v1/token")
    suspend fun refresh(
        @Query("grant_type") grantType: String = "refresh_token",
        @Body request: RefreshTokenRequest
    ): Response<AuthResponse>

    @POST("auth/v1/logout")
    suspend fun signOut(@Header("Authorization") authorization: String): Response<Unit>
}

interface DatabaseApi {
    @GET("rest/v1/programs")
    suspend fun programs(
        @Query("select") select: String = "id,code,name,faculty_name",
        @Query("order") order: String = "faculty_name.asc,name.asc"
    ): Response<List<Program>>

    @GET("rest/v1/plans")
    suspend fun plans(
        @Query("program_id") programId: String,
        @Query("select") select: String = "id,program_id,name,source_plan_id",
        @Query("order") order: String = "name.desc"
    ): Response<List<Plan>>

    @GET("rest/v1/plan_courses")
    suspend fun courses(
        @Query("plan_id") planId: String,
        @Query("select") select: String = "id,plan_id,semester,position,code,name,credit,ects",
        @Query("order") order: String = "semester.asc,position.asc"
    ): Response<List<PlanCourse>>

    @GET("rest/v1/user_profiles")
    suspend fun profile(
        @Query("user_id") userId: String,
        @Query("select") select: String = "user_id,selected_plan_id",
        @Query("limit") limit: Int = 1
    ): Response<List<UserProfile>>

    @POST("rest/v1/user_profiles")
    suspend fun upsertProfile(
        @Query("on_conflict") onConflict: String = "user_id",
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=representation",
        @Body profile: UserProfile
    ): Response<List<UserProfile>>

    @GET("rest/v1/user_grades")
    suspend fun grades(
        @Query("user_id") userId: String,
        @Query("select") select: String = "id,user_id,plan_course_id,grade"
    ): Response<List<UserGrade>>

    @POST("rest/v1/user_grades")
    suspend fun upsertGrade(
        @Query("on_conflict") onConflict: String = "user_id,plan_course_id",
        @Header("Prefer") prefer: String = "resolution=merge-duplicates,return=representation",
        @Body grade: UserGrade
    ): Response<List<UserGrade>>

    @DELETE("rest/v1/user_grades")
    suspend fun deleteGrade(
        @Query("user_id") userId: String,
        @Query("plan_course_id") courseId: String
    ): Response<Unit>
}
