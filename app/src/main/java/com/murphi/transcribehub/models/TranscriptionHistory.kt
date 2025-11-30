package com.murphi.transcribehub.models

import java.io.Serializable

data class TranscriptionHistory(
    val id: String = "",
    val fileName: String = "",
    val fileType: String = "", // "audio" ou "video"
    val fileSizeInMB: Double = 0.0,
    val transcription: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val languageCode: String = "pt",
    val pdfPath: String = ""
) : Serializable {

    fun getFormattedDate(): String {
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    fun getFormattedSize(): String {
        return String.format("%.2f MB", fileSizeInMB)
    }
}