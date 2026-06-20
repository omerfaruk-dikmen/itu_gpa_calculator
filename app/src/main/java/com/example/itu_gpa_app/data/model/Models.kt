package com.example.itu_gpa_app.data.model

import com.google.gson.annotations.SerializedName

data class Program(
    val id: Long,
    val code: String,
    val name: String,
    @SerializedName("faculty_name") val facultyName: String
)

data class Plan(
    val id: Long,
    @SerializedName("program_id") val programId: Long,
    val name: String,
    @SerializedName("source_plan_id") val sourcePlanId: Long?
)

data class PlanCourse(
    val id: Long,
    @SerializedName("plan_id") val planId: Long,
    val semester: Int,
    val position: Int,
    val code: String?,
    val name: String,
    val credit: Double,
    val ects: Double?
)

data class UserProfile(
    @SerializedName("user_id") val userId: String,
    @SerializedName("selected_plan_id") val selectedPlanId: Long
)

data class UserGrade(
    val id: Long? = null,
    @SerializedName("user_id") val userId: String,
    @SerializedName("plan_course_id") val planCourseId: Long,
    val grade: String
)

data class EmailPasswordRequest(val email: String, val password: String)
data class RefreshTokenRequest(@SerializedName("refresh_token") val refreshToken: String)

data class AuthUser(val id: String, val email: String?)

data class AuthResponse(
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("refresh_token") val refreshToken: String?,
    @SerializedName("expires_in") val expiresIn: Long?,
    val user: AuthUser?
)

data class ApiError(
    val message: String? = null,
    @SerializedName("error_description") val errorDescription: String? = null,
    val error: String? = null
)
