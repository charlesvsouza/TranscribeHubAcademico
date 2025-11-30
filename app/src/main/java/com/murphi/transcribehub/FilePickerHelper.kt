package com.murphi.transcribehub

import android.content.Context
import android.content.Intent
import android.net.Uri

object FilePickerHelper {

    // Tipos MIME permitidos para áudio
    private val AUDIO_TYPES = arrayOf(
        "audio/mpeg",
        "audio/wav",
        "audio/ogg",
        "audio/mp4",
        "audio/aac",
        "audio/*"
    )

    // Tipos MIME permitidos para vídeo
    private val VIDEO_TYPES = arrayOf(
        "video/mp4",
        "video/mpeg",
        "video/quicktime",
        "video/x-msvideo",
        "video/x-matroska",
        "video/*"
    )

    // Extensões permitidas para áudio
    private val AUDIO_EXTENSIONS = setOf(
        "mp3", "wav", "ogg", "m4a", "aac", "flac", "wma"
    )

    // Extensões permitidas para vídeo
    private val VIDEO_EXTENSIONS = setOf(
        "mp4", "avi", "mov", "mkv", "flv", "wmv", "webm", "3gp"
    )

    /**
     * Abre o file picker para selecionar áudio
     */
    fun openAudioPicker(context: Context): Intent {
        return Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "audio/*"
            putExtra(Intent.EXTRA_MIME_TYPES, AUDIO_TYPES)
            addCategory(Intent.CATEGORY_OPENABLE)
        }
    }

    /**
     * Abre o file picker para selecionar vídeo
     */
    fun openVideoPicker(context: Context): Intent {
        return Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "video/*"
            putExtra(Intent.EXTRA_MIME_TYPES, VIDEO_TYPES)
            addCategory(Intent.CATEGORY_OPENABLE)
        }
    }

    /**
     * Valida se o arquivo é um áudio válido
     */
    fun isValidAudio(fileName: String): Boolean {
        val extension = fileName.substringAfterLast(".").lowercase()
        return extension in AUDIO_EXTENSIONS
    }

    /**
     * Valida se o arquivo é um vídeo válido
     */
    fun isValidVideo(fileName: String): Boolean {
        val extension = fileName.substringAfterLast(".").lowercase()
        return extension in VIDEO_EXTENSIONS
    }

    /**
     * Extrai o nome do arquivo da URI
     */
    fun getFileName(context: Context, uri: Uri): String {
        var fileName = "arquivo"

        try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val displayNameIndex = it.getColumnIndex("_display_name")
                    if (displayNameIndex >= 0) {
                        fileName = it.getString(displayNameIndex)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return fileName
    }

    /**
     * Obtém o tamanho do arquivo em MB
     */
    fun getFileSizeInMB(context: Context, uri: Uri): Double {
        var sizeInBytes = 0L

        try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val sizeIndex = it.getColumnIndex("_size")
                    if (sizeIndex >= 0) {
                        sizeInBytes = it.getLong(sizeIndex)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return sizeInBytes / (1024.0 * 1024.0) // Converter para MB
    }
}