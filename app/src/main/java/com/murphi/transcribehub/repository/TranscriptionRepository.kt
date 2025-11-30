package com.murphi.transcribehub.repository

import android.content.Context
import android.net.Uri
import com.murphi.transcribehub.FilePickerHelper
import com.murphi.transcribehub.RetrofitClient
import com.murphi.transcribehub.TranscriptionApi
import com.murphi.transcribehub.models.TranscriptResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class TranscriptionRepository(private val context: Context) {

    private val api: TranscriptionApi = RetrofitClient.createService(TranscriptionApi::class.java)

    /**
     * Faz upload do arquivo e retorna a URL
     */
    suspend fun uploadFile(fileUri: Uri): Result<String> {
        return try {
            val fileName = FilePickerHelper.getFileName(context, fileUri)
            val inputStream = context.contentResolver.openInputStream(fileUri)
                ?: return Result.failure(Exception("Não foi possível abrir o arquivo"))

            val file = File(context.cacheDir, fileName)
            file.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }

            val requestBody = file.asRequestBody("application/octet-stream".toMediaType())
            val response = api.uploadFile(requestBody)

            if (response.isSuccessful) {
                val uploadUrl = response.body()?.upload_url
                if (uploadUrl != null) {
                    file.delete() // Limpar arquivo temporário
                    Result.success(uploadUrl)
                } else {
                    Result.failure(Exception("URL de upload não retornada"))
                }
            } else {
                Result.failure(Exception("Erro no upload: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Submete o arquivo para transcrição
     */
    suspend fun submitTranscription(audioUrl: String, languageCode: String = "pt"): Result<String> {
        return try {
            val request = TranscriptionApi.SubmitTranscriptionRequest(
                audio_url = audioUrl,
                language_code = languageCode
            )

            val response = api.submitTranscription(request)

            if (response.isSuccessful) {
                val transcriptionId = response.body()?.id
                if (transcriptionId != null) {
                    Result.success(transcriptionId)
                } else {
                    Result.failure(Exception("ID de transcrição não retornado"))
                }
            } else {
                Result.failure(Exception("Erro na submissão: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtém o status e resultado da transcrição
     */
    suspend fun getTranscription(transcriptionId: String): Result<TranscriptResponse> {
        return try {
            val response = api.getTranscription(transcriptionId)

            if (response.isSuccessful) {
                val transcript = response.body()
                if (transcript != null) {
                    Result.success(transcript)
                } else {
                    Result.failure(Exception("Resposta vazia da API"))
                }
            } else {
                Result.failure(Exception("Erro ao obter transcrição: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Aguarda a conclusão da transcrição com polling
     */
    suspend fun waitForTranscription(
        transcriptionId: String,
        maxAttempts: Int = 120,
        delayMs: Long = 5000
    ): Result<String> {
        return try {
            repeat(maxAttempts) { attempt ->
                val result = getTranscription(transcriptionId)

                result.onSuccess { transcript ->
                    when (transcript.status) {
                        "completed" -> {
                            if (transcript.text != null) {
                                return Result.success(transcript.text)
                            } else {
                                return Result.failure(Exception("Transcrição vazia"))
                            }
                        }
                        "error" -> {
                            return Result.failure(Exception("Erro na transcrição: ${transcript.error}"))
                        }
                        "processing", "queued" -> {
                            // Continuar aguardando
                            Thread.sleep(delayMs)
                        }
                    }
                }

                result.onFailure {
                    if (attempt == maxAttempts - 1) {
                        return Result.failure(it)
                    }
                    Thread.sleep(delayMs)
                }
            }

            Result.failure(Exception("Timeout: Transcrição não foi concluída em tempo hábil"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Transcreve um arquivo completo (upload + submit + wait)
     */
    suspend fun transcribeFile(
        fileUri: Uri,
        languageCode: String = "pt"
    ): Result<String> {
        return try {
            // Passo 1: Upload do arquivo
            val uploadResult = uploadFile(fileUri)
            if (uploadResult.isFailure) {
                return Result.failure(uploadResult.exceptionOrNull() ?: Exception("Erro no upload"))
            }

            val audioUrl = uploadResult.getOrNull() ?: return Result.failure(Exception("URL não obtida"))

            // Passo 2: Submeter para transcrição
            val submitResult = submitTranscription(audioUrl, languageCode)
            if (submitResult.isFailure) {
                return Result.failure(submitResult.exceptionOrNull() ?: Exception("Erro na submissão"))
            }

            val transcriptionId = submitResult.getOrNull() ?: return Result.failure(Exception("ID não obtido"))

            // Passo 3: Aguardar conclusão
            return waitForTranscription(transcriptionId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}