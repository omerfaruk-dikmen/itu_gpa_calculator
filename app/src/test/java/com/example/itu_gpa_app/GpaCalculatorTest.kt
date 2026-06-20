package com.example.itu_gpa_app

import com.example.itu_gpa_app.data.model.PlanCourse
import com.example.itu_gpa_app.domain.GpaCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GpaCalculatorTest {
    private val courses = listOf(
        PlanCourse(1, 10, 1, 1, "MAT 103E", "Mathematics I", 4.0, 6.0),
        PlanCourse(2, 10, 1, 2, "FIZ 101E", "Physics I", 3.0, 5.0),
        PlanCourse(3, 10, 1, 3, null, "ITB Elective I", 2.0, 3.0)
    )

    @Test
    fun `uses credit weighted plus grades`() {
        val result = GpaCalculator.calculate(courses, mapOf(1L to "BA+", 2L to "BB+"))
        assertEquals((4 * 3.75 + 3 * 3.25) / 7, result!!, 0.0001)
    }

    @Test
    fun `ignores courses without grades`() {
        assertEquals(4.0, GpaCalculator.calculate(courses, mapOf(1L to "AA"))!!, 0.0)
    }

    @Test
    fun `returns null without graded credit`() {
        assertNull(GpaCalculator.calculate(courses, emptyMap()))
    }

    @Test
    fun `contains complete quarter point scale`() {
        assertEquals(3.75, GpaCalculator.gradePoints["BA+"]!!, 0.0)
        assertEquals(3.25, GpaCalculator.gradePoints["BB+"]!!, 0.0)
        assertEquals(0.75, GpaCalculator.gradePoints["FD+"]!!, 0.0)
        assertEquals(16, GpaCalculator.gradePoints.size)
    }
}
