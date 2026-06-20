package com.example.itu_gpa_app

import com.example.itu_gpa_app.data.model.Program
import com.example.itu_gpa_app.domain.CatalogSelection
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogSelectionTest {
    @Test
    fun `builds unique faculties from a full program catalog`() {
        val programs = (1L..150L).map { id ->
            Program(
                id = id,
                code = "P$id",
                name = "Program $id",
                facultyName = if (id <= 75) "Bilgisayar ve Bilişim Fakültesi" else "İşletme Fakültesi"
            )
        }

        assertEquals(
            listOf("Bilgisayar ve Bilişim Fakültesi", "İşletme Fakültesi"),
            CatalogSelection.faculties(programs)
        )
    }

    @Test
    fun `filters and alphabetically sorts programs for selected faculty`() {
        val programs = listOf(
            Program(1, "YZV", "Yapay Zeka ve Veri Mühendisliği", "Bilgisayar ve Bilişim Fakültesi"),
            Program(2, "BLG", "Bilgisayar Mühendisliği", "Bilgisayar ve Bilişim Fakültesi"),
            Program(3, "ISL", "İşletme Mühendisliği", "İşletme Fakültesi")
        )

        assertEquals(
            listOf("BLG", "YZV"),
            CatalogSelection.programsForFaculty(programs, "Bilgisayar ve Bilişim Fakültesi").map { it.code }
        )
    }

    @Test
    fun `ignores blank faculty names`() {
        val programs = listOf(Program(1, "X", "Test", "  "))
        assertEquals(emptyList<String>(), CatalogSelection.faculties(programs))
    }
}
