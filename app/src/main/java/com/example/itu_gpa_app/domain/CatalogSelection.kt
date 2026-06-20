package com.example.itu_gpa_app.domain

import com.example.itu_gpa_app.data.model.Program
import java.text.Collator
import java.util.Locale

object CatalogSelection {
    private val turkishCollator: Collator
        get() = Collator.getInstance(Locale("tr", "TR")).apply {
            strength = Collator.PRIMARY
        }

    fun faculties(programs: List<Program>): List<String> = programs
        .map { it.facultyName.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .sortedWith(turkishCollator)

    fun programsForFaculty(programs: List<Program>, faculty: String): List<Program> = programs
        .filter { it.facultyName.trim() == faculty }
        .sortedWith { first, second -> turkishCollator.compare(first.name, second.name) }
}
