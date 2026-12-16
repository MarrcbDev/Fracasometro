package com.marrdev.fracasometro

data class Profile(
    val age: Int,
    val employed: Boolean,
    val salary: String,
    val dependents: Int,
    val goals: String,
    val ideals: String,
    val context: String
)

data class Verdict(
    val score: Float,
    val title: String,
    val summary: String,
    val factors: List<String>
)
