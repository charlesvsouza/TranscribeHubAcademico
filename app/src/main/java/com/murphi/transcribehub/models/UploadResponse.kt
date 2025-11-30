package com.murphi.transcribehub.models

data class UploadResponse(
    val upload_url: String,
    val request_id: String? = null,
    val error: String? = null
)