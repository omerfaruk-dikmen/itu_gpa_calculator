package com.example.itu_gpa_app.data

import com.example.itu_gpa_app.data.local.SessionStore
import com.example.itu_gpa_app.data.local.UserSession
import com.example.itu_gpa_app.data.model.ApiError
import com.example.itu_gpa_app.data.model.AuthResponse
import com.example.itu_gpa_app.data.model.EmailPasswordRequest
import com.example.itu_gpa_app.data.model.Plan
import com.example.itu_gpa_app.data.model.PlanCourse
import com.example.itu_gpa_app.data.model.Program
import com.example.itu_gpa_app.data.model.UserGrade
import com.example.itu_gpa_app.data.model.UserProfile
import com.example.itu_gpa_app.data.remote.AuthApi
import com.example.itu_gpa_app.data.remote.DatabaseApi
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

class AppRepository(
    private val authApi: AuthApi,
    private val databaseApi: DatabaseApi,
    private val sessionStore: SessionStore
) {
    val session: UserSession? get() = sessionStore.get()

    suspend fun signIn(email: String, password: String): UserSession {
        val auth = authApi.signIn(request = EmailPasswordRequest(email.trim(), password)).bodyOrThrow()
        return saveAuth(auth, email)
    }

    suspend fun signUp(email: String, password: String): UserSession {
        val auth = authApi.signUp(EmailPasswordRequest(email.trim(), password)).bodyOrThrow()
        if (auth.accessToken == null) {
            throw IOException("E-posta doğrulaması Supabase'de hâlâ açık. Confirm email ayarını kapatın.")
        }
        return saveAuth(auth, email)
    }

    suspend fun signOut() {
        sessionStore.get()?.accessToken?.let { token ->
            runCatching { authApi.signOut("Bearer $token") }
        }
        sessionStore.clear()
    }

    suspend fun programs(): List<Program> = databaseApi.programs().bodyOrThrow()

    suspend fun plans(programId: Long): List<Plan> =
        databaseApi.plans("eq.$programId").bodyOrThrow()

    suspend fun profile(): UserProfile? {
        val userId = requireSession().userId
        return databaseApi.profile("eq.$userId").bodyOrThrow().firstOrNull()
    }

    suspend fun selectPlan(planId: Long) {
        val userId = requireSession().userId
        databaseApi.upsertProfile(profile = UserProfile(userId, planId)).bodyOrThrow()
    }

    suspend fun courses(planId: Long): List<PlanCourse> =
        databaseApi.courses("eq.$planId").bodyOrThrow()

    suspend fun grades(): List<UserGrade> {
        val userId = requireSession().userId
        return databaseApi.grades("eq.$userId").bodyOrThrow()
    }

    suspend fun saveGrade(courseId: Long, grade: String) {
        val userId = requireSession().userId
        databaseApi.upsertGrade(grade = UserGrade(userId = userId, planCourseId = courseId, grade = grade))
            .bodyOrThrow()
    }

    suspend fun removeGrade(courseId: Long) {
        val userId = requireSession().userId
        databaseApi.deleteGrade("eq.$userId", "eq.$courseId").bodyOrThrowAllowEmpty()
    }

    private fun requireSession() = sessionStore.get() ?: error("Aktif oturum bulunamadı")

    private fun saveAuth(auth: AuthResponse, fallbackEmail: String): UserSession {
        val access = auth.accessToken ?: throw IOException("Oturum anahtarı alınamadı")
        val refresh = auth.refreshToken ?: throw IOException("Yenileme anahtarı alınamadı")
        val user = auth.user ?: throw IOException("Kullanıcı bilgisi alınamadı")
        return UserSession(access, refresh, user.id, user.email ?: fallbackEmail).also(sessionStore::save)
    }
}

private val gson = Gson()

private fun errorMessage(response: Response<*>): String {
    val raw = response.errorBody()?.string()
    val parsed = runCatching { gson.fromJson(raw, ApiError::class.java) }.getOrNull()
    return parsed?.message ?: parsed?.errorDescription ?: parsed?.error
        ?: "Sunucu hatası (${response.code()})"
}

private fun <T> Response<T>.bodyOrThrow(): T {
    if (!isSuccessful) throw IOException(errorMessage(this))
    return body() ?: throw IOException("Sunucudan boş yanıt alındı")
}

private fun Response<Unit>.bodyOrThrowAllowEmpty() {
    if (!isSuccessful) throw IOException(errorMessage(this))
}
