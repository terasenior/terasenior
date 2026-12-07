package com.terapia.terasenior.treatment.repository

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertNull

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
        assertTrue(question.text.contains("reloj", ignoreCase = true))
        assertEquals("Para saber la hora", question.correctAnswer)
        assertEquals(4, question.options.size)
    }

    @Test
    fun associationQuestionsAreDistinctBeyondTheirIntroductions() {
        val questions = (1..50).map { number ->
            requireNotNull(MemoryExerciseCatalog.question("guided_memory_association_$number", 5))
        }
        assertEquals(50, questions.map { it.text.substringBefore('\n').substringAfter(": ") }.distinct().size)
        questions.forEach { question ->
            assertEquals(4, question.options.distinct().size)
            assertEquals(1, question.options.count { it == question.correctAnswer })
        }
    }

    @Test
    fun fruitCategoryHasSpecificNonOverlappingOptions() {
        val question = requireNotNull(MemoryExerciseCatalog.question("guided_memory_category_1", 5))
        assertEquals("Fruta", question.correctAnswer)
        assertEquals(setOf("Fruta", "Animal", "Medio de transporte", "Prenda de vestir"), question.options.toSet())
    }

    @Test
    fun locationExercisesHaveFiftyDifferentSituationsWithoutMisleadingImages() {
        val questions = (1..50).map { number ->
            requireNotNull(MemoryExerciseCatalog.question("guided_memory_location_$number", 5))
        }
        assertEquals(50, questions.map { it.text.substringBefore('\n').substringAfter(": ") }.distinct().size)
        questions.forEach { question ->
            assertNull(question.imageUrl)
            assertEquals(4, question.options.distinct().size)
            assertEquals(1, question.options.count { it == question.correctAnswer })
            assertTrue(question.text.contains(question.correctAnswer.lowercase()))
        }
    }
}
