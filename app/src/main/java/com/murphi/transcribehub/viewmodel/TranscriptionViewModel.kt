package com.murphi.transcribehub.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.murphi.transcribehub.FilePickerHelper
import com.murphi.transcribehub.LoggerUtil
import com.murphi.transcribehub.PerformanceMonitor
import com.murphi.transcribehub.PreferencesManager
import com.murphi.transcribehub.models.TranscriptionHistory
import com.murphi.transcribehub.repository.TranscriptionRepository
import kotlinx.coroutines.launch

class TranscriptionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TranscriptionRepository(application.applicationContext)
    private val preferencesManager = PreferencesManager(application.applicationContext)
    private val context = application.applicationContext

    // LiveData para o estado da transcrição
    private val _transcriptionState = MutableLiveData<TranscriptionState>(TranscriptionState.Idle)
    val transcriptionState: LiveData<TranscriptionState> = _transcriptionState

    // LiveData para o progresso (0-100)
    private val _progress = MutableLiveData<Int>(0)
    val progress: LiveData<Int> = _progress

    // LiveData para a transcrição atual
    private val _currentTranscription = MutableLiveData<String>("")
    val currentTranscription: LiveData<String> = _currentTranscription

    // LiveData para o histórico
    private val _history = MutableLiveData<List<TranscriptionHistory>>(emptyList())
    val history: LiveData<List<TranscriptionHistory>> = _history

    // LiveData para estatísticas
    private val _statistics = MutableLiveData<Map<String, Any>>(emptyMap())
    val statistics: LiveData<Map<String, Any>> = _statistics

    init {
        LoggerUtil.info("TranscriptionViewModel inicializado")
        loadHistory()
        loadStatistics()
    }

    /**
     * Transcreve um arquivo completo
     */
    fun transcribeFile(fileUri: Uri, languageCode: String = "pt") {
        viewModelScope.launch {
            try {
                PerformanceMonitor.startTimer("transcribeFile")

                val startTime = System.currentTimeMillis()

                // Atualizar estado para uploading
                _transcriptionState.value = TranscriptionState.Uploading
                _progress.value = 10

                LoggerUtil.info("Iniciando transcrição: $fileUri")

                // Obter informações do arquivo
                val fileName = FilePickerHelper.getFileName(context, fileUri)
                val fileSizeInMB = FilePickerHelper.getFileSizeInMB(context, fileUri)

                LoggerUtil.info("Arquivo: $fileName | Tamanho: ${String.format("%.2f", fileSizeInMB)}MB")

                // Chamar repository
                val result = repository.transcribeFile(fileUri, languageCode)

                result.onSuccess { transcription ->
                    // Sucesso
                    val endTime = System.currentTimeMillis()
                    val processingTimeSeconds = (endTime - startTime) / 1000

                    _currentTranscription.value = transcription
                    _transcriptionState.value = TranscriptionState.Success(transcription)
                    _progress.value = 100

                    LoggerUtil.info("✅ Transcrição concluída em ${processingTimeSeconds}s")

                    // Salvar no histórico
                    val history = TranscriptionHistory(
                        id = java.util.UUID.randomUUID().toString(),
                        fileName = fileName,
                        fileType = if (FilePickerHelper.isValidAudio(fileName)) "audio" else "video",
                        fileSizeInMB = fileSizeInMB,
                        transcription = transcription,
                        timestamp = System.currentTimeMillis(),
                        languageCode = languageCode
                    )

                    preferencesManager.saveTranscription(history)
                    preferencesManager.addProcessingTime(processingTimeSeconds)
                    preferencesManager.setLastLanguage(languageCode)

                    // Atualizar UI
                    loadHistory()
                    loadStatistics()

                    PerformanceMonitor.endTimer("transcribeFile")
                }

                result.onFailure { exception ->
                    // Erro
                    val errorMessage = exception.message ?: "Erro desconhecido na transcrição"
                    _transcriptionState.value = TranscriptionState.Error(errorMessage)
                    _progress.value = 0

                    LoggerUtil.error("❌ Erro na transcrição: $errorMessage", exception as Exception)
                    PerformanceMonitor.endTimer("transcribeFile")
                }
            } catch (e: Exception) {
                _transcriptionState.value = TranscriptionState.Error(e.message ?: "Erro desconhecido")
                _progress.value = 0
                LoggerUtil.error("❌ Exceção em transcribeFile", e)
            }
        }
    }
    /**
     * Carrega o histórico
     */
    fun loadHistory() {
        val historyList = preferencesManager.getHistory()
        _history.value = historyList
    }

    /**
     * Carrega estatísticas
     */
    fun loadStatistics() {
        val stats = preferencesManager.getStatistics()
        _statistics.value = stats
    }

    /**
     * Deleta uma transcrição do histórico
     */
    fun deleteFromHistory(id: String) {
        preferencesManager.deleteTranscription(id)
        loadHistory()
        loadStatistics()
    }

    /**
     * Limpa todo o histórico
     */
    fun clearHistory() {
        preferencesManager.clearHistory()
        loadHistory()
        loadStatistics()
    }

    /**
     * Limpa o estado da transcrição
     */
    fun clearTranscription() {
        _transcriptionState.value = TranscriptionState.Idle
        _currentTranscription.value = ""
        _progress.value = 0
    }

    /**
     * Retorna o estado atual
     */
    fun getCurrentState(): TranscriptionState {
        return _transcriptionState.value ?: TranscriptionState.Idle
    }

    /**
     * Retorna a transcrição atual
     */
    fun getCurrentTranscription(): String {
        return _currentTranscription.value ?: ""
    }

    /**
     * Obtém o último idioma usado
     */
    fun getLastLanguage(): String {
        return preferencesManager.getLastLanguage()
    }
}