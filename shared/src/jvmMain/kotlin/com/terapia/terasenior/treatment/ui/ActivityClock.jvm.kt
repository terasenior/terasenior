package com.terapia.terasenior.treatment.ui

actual fun platformActivityTimeMillisText(): String = System.currentTimeMillis().toString()

actual fun platformTodayIsoDate(): String = java.time.LocalDate.now().toString()
