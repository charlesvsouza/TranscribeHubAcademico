package com.murphi.transcribehub

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.murphi.transcribehub.models.TranscriptionHistory

class PreferencesManager(context: Context) {

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        "AudioVideoTextType_Prefs",
        Context.MODE_PRIVATE
    )

    private val gson = Gson()

    companion object {
        private const val KEY_HISTORY = "transcription_history"
        private const val KEY_LAST_LANGUAGE = "last_language"
        private const val KEY_TOTAL_TRANSCRIPTIONS = "total_transcriptions"
        private const val KEY_TOTAL_PROCESSING_TIME = "total_processing_time"
        private const val MAX_HISTORY_SIZE = 50
    }

    /**
     * Salva uma transcrição no histórico
     */
    fun saveTranscription(history: TranscriptionHistory) {
        val currentHistory = getHistory().toMutableList()

        // Adicionar no início da lista
        currentHistory.add(0, history)

        // Manter apenas os últimos 50 itens
        if (currentHistory.size > MAX_HISTORY_SIZE) {
            currentHistory.removeAt(currentHistory.size - 1)
        }

        val json = gson.toJson(currentHistory)
        sharedPreferences.edit().putString(KEY_HISTORY, json).apply()

        // Incrementar contador
        val totalTranscriptions = getTotalTranscriptions() + 1
        sharedPreferences.edit().putInt(KEY_TOTAL_TRANSCRIPTIONS, totalTranscriptions).apply()
    }

    /**
     * Obtém o histórico de transcrições
     */
    fun getHistory(): List<TranscriptionHistory> {
        return try {
            val json = sharedPreferences.getString(KEY_HISTORY, "[]") ?: "[]"
            val type = object : com.google.gson.reflect.TypeToken<List<TranscriptionHistory>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Obtém uma transcrição específica pelo ID
     */
    fun getTranscriptionById(id: String): TranscriptionHistory? {
        return getHistory().find { it.id == id }
    }

    /**
     * Deleta uma transcrição do histórico
     */
    fun deleteTranscription(id: String) {
        val currentHistory = getHistory().toMutableList()
        currentHistory.removeAll { it.id == id }

        val json = gson.toJson(currentHistory)
        sharedPreferences.edit().putString(KEY_HISTORY, json).apply()
    }

    /**
     * Limpa todo o histórico
     */
    fun clearHistory() {
        sharedPreferences.edit().putString(KEY_HISTORY, "[]").apply()
    }

    /**
     * Salva o último idioma usado
     */
    fun setLastLanguage(languageCode: String) {
        sharedPreferences.edit().putString(KEY_LAST_LANGUAGE, languageCode).apply()
    }

    /**
     * Obtém o último idioma usado
     */
    fun getLastLanguage(): String {
        return sharedPreferences.getString(KEY_LAST_LANGUAGE, "pt") ?: "pt"
    }

    /**
     * Obtém o total de transcrições realizadas
     */
    fun getTotalTranscriptions(): Int {
        return sharedPreferences.getInt(KEY_TOTAL_TRANSCRIPTIONS, 0)
    }

    /**
     * Obtém o tempo total de processamento em segundos
     */
    fun getTotalProcessingTime(): Long {
        return sharedPreferences.getLong(KEY_TOTAL_PROCESSING_TIME, 0)
    }

    /**
     * Adiciona tempo de processamento
     */
    fun addProcessingTime(seconds: Long) {
        val currentTime = getTotalProcessingTime()
        sharedPreferences.edit().putLong(KEY_TOTAL_PROCESSING_TIME, currentTime + seconds).apply()
    }

    /**
     * Obtém estatísticas gerais
     */
    fun getStatistics(): Map<String, Any> {
        return mapOf(
            "totalTranscriptions" to getTotalTranscriptions(),
            "totalProcessingTime" to getTotalProcessingTime(),
            "historySize" to getHistory().size,
            "lastLanguage" to getLastLanguage()
        )
    }
}