package com.terapia.terasenior.treatment.repository

actual fun currentOrientationLocalDateTimeIso(): String =
    java.time.LocalDateTime.now().toString()
