package com.murphi.audioevideotextotype

import android.content.Context
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.properties.TextAlignment
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object PdfGenerator {

        /**
     * Gera um PDF com a transcrição
     */
    fun generatePdf(
        context: Context,
        fileName: String,
        transcription: String
    ): Result<File> {
        return try {
            // Criar diretório para salvar PDFs no armazenamento externo do app
            val pdfDir = File(context.getExternalFilesDir(null), "Transcriptions")
            if (!pdfDir.exists()) {
                pdfDir.mkdirs()
            }

            // Gerar nome do arquivo PDF
            val timestamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault()).format(java.util.Date())
            val pdfFileName = "Transcription_${timestamp}.pdf"
            val pdfFile = File(pdfDir, pdfFileName)

            // Criar PDF
            val writer = com.itextpdf.kernel.pdf.PdfWriter(pdfFile)
            val pdfDocument = com.itextpdf.kernel.pdf.PdfDocument(writer)
            val document = com.itextpdf.layout.Document(pdfDocument)

            // Adicionar título
            val title = com.itextpdf.layout.element.Paragraph("TranscribeHub - Transcrição")
                .setFontSize(24f)
                .setBold()
                .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER)
                .setMarginBottom(20f)
            document.add(title)

            // Adicionar informações do arquivo
            val dateTime = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
            
            val info = com.itextpdf.layout.element.Paragraph()
                .setFontSize(10f)
                .add("Arquivo: $fileName\n")
                .add("Data: $dateTime\n")
                .add("Idioma: Português\n")
                .add("Caminho: ${pdfFile.absolutePath}\n")
                .setMarginBottom(20f)
            document.add(info)

            // Adicionar linha separadora
            val separator = com.itextpdf.layout.element.Paragraph("_".repeat(80))
                .setFontSize(8f)
                .setMarginBottom(20f)
            document.add(separator)

            // Adicionar transcrição
            val content = com.itextpdf.layout.element.Paragraph(transcription)
                .setFontSize(11f)
                .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.JUSTIFIED)
                .setMarginBottom(20f)
            document.add(content)

            // Adicionar rodapé
            val footer = com.itextpdf.layout.element.Paragraph()
                .setFontSize(8f)
                .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER)
                .add("\n\nGerado por TranscribeHub\nArmazenado em: ${pdfFile.absolutePath}")
            document.add(footer)

            // Fechar documento
            document.close()

            Result.success(pdfFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtém o diretório de transcrições
     */
    fun getTranscriptionDirectory(context: Context): File {
        val dir = File(context.getExternalFilesDir(null), "Transcriptions")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * Lista todos os PDFs gerados
     */
    fun listGeneratedPdfs(context: Context): List<File> {
        val dir = getTranscriptionDirectory(context)
        return dir.listFiles()?.filter { it.extension == "pdf" } ?: emptyList()
    }

    /**
     * Deleta um PDF
     */
    fun deletePdf(file: File): Boolean {
        return file.delete()
    }
}