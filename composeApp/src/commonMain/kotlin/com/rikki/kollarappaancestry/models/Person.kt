package com.rikki.kollarappaancestry.models


import kotlinx.serialization.Serializable

@Serializable
data class Person(
    val id: String,
    val firstName: String,
    val lastName: String,
    val birthDate: String? = null,
    val gender: String? = null,
    // ... other fields
)