package com.sellmate.app.ui.screens

import kotlin.math.absoluteValue

private val REF_PATTERN = Regex("^([A-Z]{3})\\s*-?\\s*(\\d{1,})$")
private val REF_LABELS = mapOf(
    "LIV" to "LIVRE",
    "VET" to "VETEMENT",
    "JEU" to "JEU",
    "ELE" to "ELECTRO",
    "MOB" to "MOBILIER",
    "VAI" to "VAISSELLE",
    "BAR" to "BARBIE",
    "VHS" to "VHS"
)

fun toEuroLabel(cents: Long): String {
    val sign = if (cents < 0) "-" else ""
    val value = cents.absoluteValue
    val euros = value / 100
    val remainder = (value % 100).toString().padStart(2, '0')
    return "$sign$euros,$remainder €"
}

fun toReadableReference(reference: String): String {
    val clean = reference.trim().uppercase()
    val match = REF_PATTERN.matchEntire(clean) ?: return clean
    val label = REF_LABELS[match.groupValues[1]] ?: match.groupValues[1]
    val sequence = match.groupValues[2].toIntOrNull()?.toString()?.padStart(3, '0') ?: match.groupValues[2]
    return "$label $sequence"
}
