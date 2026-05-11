package com.amitsinghrana.dsarevisionnotes.presentation.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

fun formatUpdatedDate(value: String): String = runCatching {
    val formatter = DateTimeFormatter
        .ofLocalizedDate(FormatStyle.MEDIUM)
        .withLocale(Locale.getDefault())
        .withZone(ZoneId.systemDefault())
    "Updated ${formatter.format(Instant.parse(value))}"
}.getOrElse {
    if (value.isBlank()) "Updated date unavailable" else "Updated $value"
}
