package com.example.itu_gpa_app

import com.example.itu_gpa_app.data.remote.DatabaseApi
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class SupabaseApiContractTest {
    private lateinit var server: MockWebServer
    private lateinit var api: DatabaseApi

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DatabaseApi::class.java)
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `program catalog maps snake case fields`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody(
            """[{"id":1,"code":"BLG","name":"Bilgisayar Mühendisliği","faculty_name":"Bilgisayar ve Bilişim Fakültesi"}]"""
        ))

        val response = api.programs()
        val request = server.takeRequest()

        assertEquals("Bilgisayar ve Bilişim Fakültesi", response.body()!!.single().facultyName)
        assertEquals("/rest/v1/programs", request.requestUrl!!.encodedPath)
        assertEquals("faculty_name.asc,name.asc", request.requestUrl!!.queryParameter("order"))
    }

    @Test
    fun `plans request filters by selected program id`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody(
            """[{"id":99,"program_id":42,"name":"2024-2025 / Güz Dönemi Sonrası","source_plan_id":null}]"""
        ))

        val response = api.plans("eq.42")
        val request = server.takeRequest()

        assertEquals(42L, response.body()!!.single().programId)
        assertEquals("/rest/v1/plans", request.requestUrl!!.encodedPath)
        assertEquals("eq.42", request.requestUrl!!.queryParameter("program_id"))
    }
}
