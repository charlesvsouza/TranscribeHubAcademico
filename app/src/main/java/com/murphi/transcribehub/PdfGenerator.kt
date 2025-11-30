package com.murphi.transcribehub

import android.content.Context
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.io.font.constants.StandardFonts
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.geom.PageSize
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfGenerator {

    fun generatePdf(context: Context, fileName: String, transcriptionText: String): File? {
        return try {
            val pdfFile = File(context.getExternalFilesDir(null), "${fileName}_transcription.pdf")
            val writer = PdfWriter(FileOutputStream(pdfFile))
            val pdf = PdfDocument(writer)
            val document = Document(pdf, PageSize.A4)

            val font = PdfFontFactory.createFont(StandardFonts.HELVETICA)
            val boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD)

            // Título
            document.add(
                Paragraph("TranscribeHub - Relatório de Transcrição")
                    .setFont(boldFont)
                    .setFontSize(18f)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20f)
            )

            // Data
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
            val date = dateFormat.format(Date())
            document.add(
                Paragraph("Data: $date")
                    .setFont(font)
                    .setFontSize(12f)
                    .setMarginBottom(10f)
            )

            // Nome do arquivo
            document.add(
                Paragraph("Arquivo: $fileName")
                    .setFont(font)
                    .setFontSize(12f)
                    .setMarginBottom(20f)
            )

            // Conteúdo
            document.add(
                Paragraph("Conteúdo da Transcrição:")
                    .setFont(boldFont)
                    .setFontSize(14f)
                    .setMarginBottom(10f)
            )

            document.add(
                Paragraph(transcriptionText)
                    .setFont(font)
                    .setFontSize(11f)
                    .setTextAlignment(TextAlignment.JUSTIFIED)
            )

            document.close()
            pdfFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}