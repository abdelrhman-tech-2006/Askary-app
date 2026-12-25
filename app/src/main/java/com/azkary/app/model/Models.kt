package com.azkary.app.model

data class DhikrItem(
    val id: String,
    val categoryId: String,
    val textArabic: String,
    val countTarget: Int,
    val virtue: String = "",
    val reference: String = "",
    val transliteration: String = ""
)

data class DhikrCategory(
    val id: String,
    val titleArabic: String,
    val titleEnglish: String,
    val description: String,
    val iconName: String
)

data class TasbeehPhrase(
    val id: String,
    val textArabic: String,
    val transliteration: String,
    val defaultTarget: Int = 33
)
