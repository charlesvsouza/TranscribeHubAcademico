package com.murphi.transcribehub

import android.app.ActivityManager
import android.content.Context
import kotlin.math.roundToInt

object PerformanceMonitor {

    private val startTimes = mutableMapOf<String, Long>()

    /**
     * Inicia medição de tempo
     */
    fun startTimer(operationName: String) {
        startTimes[operationName] = System.currentTimeMillis()
        LoggerUtil.debug("⏱️ Timer iniciado: $operationName")
    }

    /**
     * Finaliza medição de tempo
     */
    fun endTimer(operationName: String): Long {
        val startTime = startTimes.remove(operationName) ?: return 0
        val duration = System.currentTimeMillis() - startTime
        LoggerUtil.info("⏱️ $operationName levou ${duration}ms")
        return duration
    }

    /**
     * Obtém uso de memória em MB
     */
    fun getMemoryUsageInMB(): Double {
        val runtime = Runtime.getRuntime()
        val usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024.0 * 1024.0)
        LoggerUtil.debug("💾 Memória usada: ${usedMemory.roundToInt()}MB")
        return usedMemory
    }

    /**
     * Obtém memória máxima disponível em MB
     */
    fun getMaxMemoryInMB(): Double {
        val runtime = Runtime.getRuntime()
        return runtime.maxMemory() / (1024.0 * 1024.0)
    }

    /**
     * Obtém memória nativa usada em MB
     */
    fun getNativeMemoryInMB(): Double {
        return try {
            val runtime = Runtime.getRuntime()
            (runtime.totalMemory() - runtime.freeMemory()) / (1024.0 * 1024.0)
        } catch (e: Exception) {
            LoggerUtil.error("Erro ao obter memória nativa", e)
            0.0
        }
    }

    /**
     * Obtém informações de memória do sistema
     */
    fun getSystemMemoryInfo(context: Context): Map<String, Any> {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)

        return mapOf(
            "totalMemory" to (memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)), // GB
            "availableMemory" to (memInfo.availMem / (1024.0 * 1024.0 * 1024.0)), // GB
            "isLowMemory" to memInfo.lowMemory,
            "appMemory" to getMemoryUsageInMB(),
            "maxAppMemory" to getMaxMemoryInMB()
        )
    }

    /**
     * Força coleta de lixo
     */
    fun forceGarbageCollection() {
        LoggerUtil.debug("🗑️ Forçando coleta de lixo...")
        System.gc()
        Runtime.getRuntime().gc()
    }

    /**
     * Gera relatório de performance
     */
    fun generatePerformanceReport(context: Context): String {
        val memInfo = getSystemMemoryInfo(context)
        val report = """
            ===== RELATÓRIO DE PERFORMANCE =====
            Memória do App: ${(memInfo["appMemory"] as Double).roundToInt()}MB
            Máximo do App: ${(memInfo["maxAppMemory"] as Double).roundToInt()}MB
            Memória Total do Sistema: ${String.format("%.2f", memInfo["totalMemory"])}GB
            Memória Disponível: ${String.format("%.2f", memInfo["availableMemory"])}GB
            Memória Baixa: ${memInfo["isLowMemory"]}
            Tamanho do Cache: ${String.format("%.2f", CacheManager.getCacheSizeInMB())}MB
            ====================================
        """.trimIndent()

        LoggerUtil.info(report)
        return report
    }
}