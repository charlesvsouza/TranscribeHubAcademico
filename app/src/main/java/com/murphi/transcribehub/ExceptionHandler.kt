package com.murphi.transcribehub

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class ExceptionHandler(private val context: Context) : Thread.UncaughtExceptionHandler {

    private val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()

    override fun uncaughtException(thread: Thread, exception: Throwable) {
        try {
            // Log da exceção
            LoggerUtil.error("Exceção não capturada em thread: ${thread.name}", exception as Exception)

            // Salvar em arquivo
            saveExceptionToFile(exception)

            // Chamar handler padrão
            defaultHandler?.uncaughtException(thread, exception)
        } catch (e: Exception) {
            LoggerUtil.error("Erro ao tratar exceção", e)
        }
    }

    /**
     * Salva exceção em arquivo para análise posterior
     */
    private fun saveExceptionToFile(exception: Throwable) {
        try {
            val logsDir = File(context.getExternalFilesDir(null), "Logs")
            if (!logsDir.exists()) {
                logsDir.mkdirs()
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val logFile = File(logsDir, "crash_${timestamp}.log")

            val stackTrace = exception.stackTraceToString()
            logFile.writeText(stackTrace)

            LoggerUtil.info("Exceção salva em: ${logFile.absolutePath}")
        } catch (e: Exception) {
            LoggerUtil.error("Erro ao salvar exceção em arquivo", e)
        }
    }

    companion object {
        /**
         * Inicializa o handler de exceções
         */
        fun init(context: Context) {
            Thread.setDefaultUncaughtExceptionHandler(ExceptionHandler(context))
            LoggerUtil.info("ExceptionHandler inicializado")
        }
    }
}