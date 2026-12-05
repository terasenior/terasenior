package com.terapia.terasenior.treatment.repository

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MemoryExerciseCatalogTest {
    @Test
    fun allMemoryQuestionsHaveUniqueOptionsAndOneCorrectAnswer() {
        for (exercise in MemoryExerciseCatalog.items) {
            for (level in 1..5) {
                val question = requireNotNull(MemoryExerciseCatalog.question(exercise.id, level))
                assertEquals(question.options.size, question.options.distinct().size, exercise.id)
                assertEquals(1, question.options.count { it == question.correctAnswer }, exercise.id)
            }
        }
    }

    @Test
    fun clockAssociationAsksForItsFunction() {
        val question = requireNotNull(MemoryExerciseCatalog.question("guided_memory_association_5", 5))
        assertTrue(question.text.contains("Reloj"))
        assertEquals("Saber la hora", question.correctAnswer)
        assertEquals(4, question.options.size)
    }
}
