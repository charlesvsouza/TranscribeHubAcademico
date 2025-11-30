package com.murphi.transcribehub.viewmodel

sealed class TranscriptionState {
    object Idle : TranscriptionState()
    object Uploading : TranscriptionState()
    object Processing : TranscriptionState()
    data class Success(val transcription: String) : TranscriptionState()
    data class Error(val message: String) : TranscriptionState()
}