package com.murphi.transcribehub

import android.util.Log

object LoggerUtil {

    private const val TAG = "AudioVideoTextType"
    private var isDebugMode = true

    /**
     * Log de informação
     */
    fun info(message: String) {
        if (isDebugMode) {
            Log.i(TAG, message)
        }
    }

    /**
     * Log de erro
     */
    fun error(message: String, exception: Exception? = null) {
        if (isDebugMode) {
            Log.e(TAG, message, exception)
        }
    }

    /**
     * Log de aviso
     */
    fun warning(message: String) {
        if (isDebugMode) {
            Log.w(TAG, message)
        }
    }

    /**
     * Log de debug
     */
    fun debug(message: String) {
        if (isDebugMode) {
            Log.d(TAG, message)
        }
    }

    /**
     * Log de verbose
     */
    fun verbose(message: String) {
        if (isDebugMode) {
            Log.v(TAG, message)
        }
    }

    /**
     * Ativa/Desativa modo debug
     */
    fun setDebugMode(enabled: Boolean) {
        isDebugMode = enabled
    }
}