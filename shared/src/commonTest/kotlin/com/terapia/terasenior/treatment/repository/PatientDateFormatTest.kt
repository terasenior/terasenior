package com.terapia.terasenior.treatment.repository

import com.terapia.terasenior.util.DateUtils
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PatientDateFormatTest {
    @Test
    fun datesRoundTripWithoutChangingTheDay() {
        for (date in listOf("10-08-2026", "29-02-2024", "31-12-1990")) {
            assertTrue(DateUtils.isValidUserDate(date))
            assertEquals(date, DateUtils.toUserFormat(DateUtils.toDbFormat(date)))
        }
        assertEquals("10-08-2026", DateUtils.toUserFormat("2026-08-10"))
        assertEquals("10-08-2026 14:25", DateUtils.toUserDateTime("2026-08-10T14:25:30Z"))
    }

    @Test
    fun rejectsInvalidOrAmbiguousInput() {
        for (date in listOf("2026-08-10", "31-02-2026", "29-02-2025", "1-01-2026", "00-01-2026", "01-13-2026", "01-01-0000")) {
            assertFalse(DateUtils.isValidUserDate(date), date)
        }
        assertTrue(DateUtils.isValidUserDate(""))
    }
}
