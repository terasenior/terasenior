package com.terapia.terasenior.treatment.repository

import com.terapia.terasenior.util.SpanishPhone
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SpanishPhoneTest {
    @Test
    fun acceptsOptionalSpanishFixedAndMobileNumbers() {
        listOf("", "   ", "612345678", "712345678", "742345678", "924123456", "812345678",
            "+34 612 345 678", "0034 924-123-456", "+34 (924) 123 456").forEach {
            assertTrue(SpanishPhone.isValid(it), it)
        }
    }

    @Test
    fun rejectsInvalidLengthsPrefixesAndText() {
        listOf("66578181812", "61234567", "6123456789", "752345678", "512345678", "123456789", "900123456", "800123456",
            "+44 612345678", "++34612345678", "61234567a", "612345678, 924123456").forEach {
            assertFalse(SpanishPhone.isValid(it), it)
        }
    }
}
