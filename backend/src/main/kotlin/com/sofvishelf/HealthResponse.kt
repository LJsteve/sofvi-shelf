package com.sofvishelf

import kotlinx.serialization.Serializable

@Serializable
data class HealthResponse(
    val status: String,
)
