package com.murphi.transcribehub

import android.app.Application

class AudioVideoTextTypeApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Inicializar componentes
        LoggerUtil.setDebugMode(true)
        LoggerUtil.info("🚀 Aplicação iniciada")

        CacheManager.init(this)
        ExceptionHandler.init(this)

        // Gerar relatório inicial
        PerformanceMonitor.generatePerformanceReport(this)
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)

        when (level) {
            TRIM_MEMORY_RUNNING_CRITICAL -> {
                LoggerUtil.warning("⚠️ Memória crítica! Limpando cache...")
                CacheManager.clearCache()
                PerformanceMonitor.forceGarbageCollection()
            }
            TRIM_MEMORY_RUNNING_LOW -> {
                LoggerUtil.warning("⚠️ Memória baixa. Otimizando...")
                PerformanceMonitor.forceGarbageCollection()
            }
        }
    }
}