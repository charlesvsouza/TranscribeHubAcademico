package com.murphi.transcribehub

import com.murphi.transcribehub.models.TranscriptResponse
import com.murphi.transcribehub.models.UploadResponse
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface TranscriptionApi {

    /**
     * Faz upload do arquivo de áudio/vídeo
     */
    @POST("upload")
    suspend fun uploadFile(
        @Body file: RequestBody
    ): Response<UploadResponse>

    /**
     * Submete o arquivo para transcrição
     */
    @POST("transcript")
    suspend fun submitTranscription(
        @Body request: SubmitTranscriptionRequest
    ): Response<TranscriptResponse>

    /**
     * Obtém o status e resultado da transcrição
     */
    @GET("transcript/{id}")
    suspend fun getTranscription(
        @Path("id") transcriptionId: String
    ): Response<TranscriptResponse>

    data class SubmitTranscriptionRequest(
        val audio_url: String,
        val language_code: String = "pt"
    )
}