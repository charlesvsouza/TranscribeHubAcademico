package com.murphi.transcribehub.models

data class TranscriptResponse(
    val id: String,
    val status: String,
    val text: String? = null,
    val error: String? = null,
    val language_code: String? = null
)