package com.terapia.terasenior.treatment.repository

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MemoryUseExercisesTest {
    @Test
    fun allFiftyExercisesAskAboutDifferentObjectsWithOneCorrectAnswer() {
        val questions = (1..50).map { number ->
            assertNotNull(MemoryExerciseCatalog.question("guided_memory_use_$number", 5))
        }
        assertEquals(50, questions.map { it.text }.distinct().size)
        questions.forEach { question ->
            assertEquals(4, question.options.size)
            assertEquals(4, question.options.distinct().size)
            assertEquals(1, question.options.count { it == question.correctAnswer })
            assertFalse(question.text.contains("gato", ignoreCase = true))
            assertFalse(question.text.contains("perro", ignoreCase = true))
        }
        assertTrue(questions.take(5).all { it.imageUrl == RealisticExerciseImageCatalog.memoryUseTools })
        assertTrue(questions.drop(5).all { it.imageUrl == null })
    }
}
