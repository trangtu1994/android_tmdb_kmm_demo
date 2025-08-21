package com.jetbrains.spacetutorial.model

import kotlinx.serialization.Serializable

@Serializable
data class Movie (
    val id: Long,
    val name: String = "",
    val description: String = "",
    val backdrop: String = "",
    val poster: String = "",
    val year: String = "",
    val vote: Float = 0f,
) {
    val overview: String
        get() {
            return description
        }
}

