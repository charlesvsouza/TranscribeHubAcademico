package com.murphi.transcribehub

import android.content.Context
import java.io.File

object CacheManager {

    private var cacheDir: File? = null

    /**
     * Inicializa o gerenciador de cache
     */
    fun init(context: Context) {
        cacheDir = context.cacheDir
        LoggerUtil.info("CacheManager inicializado em: ${cacheDir?.absolutePath}")
    }

    /**
     * Salva dados em cache
     */
    fun saveToCache(fileName: String, data: String): Boolean {
        return try {
            val file = File(cacheDir, fileName)
            file.writeText(data)
            LoggerUtil.info("Dados salvos em cache: $fileName")
            true
        } catch (e: Exception) {
            LoggerUtil.error("Erro ao salvar cache: $fileName", e)
            false
        }
    }

    /**
     * Lê dados do cache
     */
    fun readFromCache(fileName: String): String? {
        return try {
            val file = File(cacheDir, fileName)
            if (file.exists()) {
                val data = file.readText()
                LoggerUtil.info("Dados lidos do cache: $fileName")
                data
            } else {
                LoggerUtil.warning("Arquivo de cache não encontrado: $fileName")
                null
            }
        } catch (e: Exception) {
            LoggerUtil.error("Erro ao ler cache: $fileName", e)
            null
        }
    }

    /**
     * Deleta arquivo do cache
     */
    fun deleteFromCache(fileName: String): Boolean {
        return try {
            val file = File(cacheDir, fileName)
            if (file.exists()) {
                file.delete()
                LoggerUtil.info("Arquivo deletado do cache: $fileName")
                true
            } else {
                false
            }
        } catch (e: Exception) {
            LoggerUtil.error("Erro ao deletar cache: $fileName", e)
            false
        }
    }

    /**
     * Limpa todo o cache
     */
    fun clearCache(): Boolean {
        return try {
            cacheDir?.deleteRecursively() ?: false
            LoggerUtil.info("Cache limpo com sucesso")
            true
        } catch (e: Exception) {
            LoggerUtil.error("Erro ao limpar cache", e)
            false
        }
    }

    /**
     * Obtém tamanho do cache em MB
     */
    fun getCacheSizeInMB(): Double {
        return try {
            val size = cacheDir?.walkTopDown()?.map { it.length() }?.sum() ?: 0
            size / (1024.0 * 1024.0)
        } catch (e: Exception) {
            LoggerUtil.error("Erro ao calcular tamanho do cache", e)
            0.0
        }
    }
}