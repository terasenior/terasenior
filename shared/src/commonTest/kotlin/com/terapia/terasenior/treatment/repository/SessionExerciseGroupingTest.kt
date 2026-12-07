package com.terapia.terasenior.treatment.repository

import com.terapia.terasenior.ui.therapy.sameGuidedExerciseGroup
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SessionExerciseGroupingTest {
    @Test
    fun consecutiveExercisesInSameSubgroupContinueTogether() {
        assertTrue(sameGuidedExerciseGroup("guided_memory_location_1", "guided_memory_location_50"))
        assertTrue(sameGuidedExerciseGroup("guided_orientation_days_2", "guided_orientation_days_3"))
    }

    @Test
    fun differentSubgroupsAndUnguidedExercisesKeepTransition() {
        assertFalse(sameGuidedExerciseGroup("guided_memory_location_1", "guided_memory_visual_1"))
        assertFalse(sameGuidedExerciseGroup("guided_memory_location_1", "guided_attention_location_2"))
        assertFalse(sameGuidedExerciseGroup("number_search", "number_search"))
        assertFalse(sameGuidedExerciseGroup("guided_memory_location_invalid", "guided_memory_location_2"))
    }
}
