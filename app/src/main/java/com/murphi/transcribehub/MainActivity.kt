package com.murphi.transcribehub

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import com.murphi.transcribehub.databinding.ActivityMainBinding
import com.murphi.transcribehub.viewmodel.TranscriptionState
import com.murphi.transcribehub.viewmodel.TranscriptionViewModel
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: TranscriptionViewModel
    private var selectedFileUri: Uri? = null
    private var selectedFileName: String = ""
    private var selectedFileType: String = "" // "audio" ou "video"

    companion object {
        private const val REQUEST_CODE_AUDIO = 1001
        private const val REQUEST_CODE_VIDEO = 1002
        private const val REQUEST_CODE_PERMISSIONS = 2001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        LoggerUtil.info("MainActivity criada")

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar ViewModel
        viewModel = ViewModelProvider(this).get(TranscriptionViewModel::class.java)

        setupUI()
        observeViewModel()
        observeHistory()
        observeStatistics()
    }

    private fun setupUI() {
        // Botão Voltar - retorna à tela de boas-vindas
        binding.btnBack.setOnClickListener {
            NavigationManager.navigateToWelcome(this)
        }

        // Botão Sair - fecha o app
        binding.btnExit.setOnClickListener {
            showExitConfirmation()
        }

        // Botão Selecionar Áudio
        binding.btnSelectAudio.setOnClickListener {
            if (PermissionHelper.hasReadStoragePermission(this)) {
                openAudioPicker()
            } else {
                requestPermissions()
            }
        }

        // Botão Selecionar Vídeo
        binding.btnSelectVideo.setOnClickListener {
            if (PermissionHelper.hasReadStoragePermission(this)) {
                openVideoPicker()
            } else {
                requestPermissions()
            }
        }

        // Botão Baixar PDF
        binding.btnDownloadPdf.setOnClickListener {
            downloadPDF()
        }
    }

    /**
     * Observa mudanças no ViewModel
     */
    private fun observeViewModel() {
        viewModel.transcriptionState.observe(this) { state ->
            when (state) {
                is TranscriptionState.Idle -> {
                    binding.progressContainer.visibility = android.view.View.GONE
                    binding.btnSelectAudio.isEnabled = true
                    binding.btnSelectVideo.isEnabled = true
                }

                is TranscriptionState.Uploading -> {
                    binding.progressContainer.visibility = android.view.View.VISIBLE
                    binding.tvProgressStatus.text = "📤 Fazendo upload do arquivo..."
                    binding.progressBar.progress = 10
                    binding.btnSelectAudio.isEnabled = false
                    binding.btnSelectVideo.isEnabled = false
                }

                is TranscriptionState.Processing -> {
                    binding.progressContainer.visibility = android.view.View.VISIBLE
                    binding.tvProgressStatus.text = "⏳ Processando transcrição..."
                    binding.progressBar.progress = 50
                    binding.btnSelectAudio.isEnabled = false
                    binding.btnSelectVideo.isEnabled = false
                }

                is TranscriptionState.Success -> {
                    binding.progressContainer.visibility = android.view.View.GONE
                    binding.tvTranscription.text = state.transcription
                    binding.btnDownloadPdf.isEnabled = true
                    binding.btnSelectAudio.isEnabled = true
                    binding.btnSelectVideo.isEnabled = true
                    showSuccess("✅ Transcrição concluída com sucesso!")
                }

                is TranscriptionState.Error -> {
                    binding.progressContainer.visibility = android.view.View.GONE
                    binding.tvTranscription.text = "❌ Erro: ${state.message}"
                    binding.btnDownloadPdf.isEnabled = false
                    binding.btnSelectAudio.isEnabled = true
                    binding.btnSelectVideo.isEnabled = true
                    showError("Erro na transcrição", state.message)
                }
            }
        }

        viewModel.progress.observe(this) { progress ->
            binding.progressBar.progress = progress
        }
    }
    /**
     * Observa o histórico
     */
    private fun observeHistory() {
        viewModel.history.observe(this) { historyList ->
            // Aqui você pode atualizar a UI com o histórico se necessário
            // Por enquanto, apenas armazenamos os dados
        }
    }

    /**
     * Observa as estatísticas
     */
    private fun observeStatistics() {
        viewModel.statistics.observe(this) { stats ->
            // Aqui você pode exibir estatísticas se necessário
            // Por enquanto, apenas armazenamos os dados
        }
    }
    /**
     * Solicita permissões de armazenamento
     */
    private fun requestPermissions() {
        ActivityCompat.requestPermissions(
            this,
            PermissionHelper.getRequiredPermissions(),
            REQUEST_CODE_PERMISSIONS
        )
    }

    /**
     * Callback de resultado de permissões
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (grantResults.isNotEmpty() && grantResults.all { it == 0 }) {
                showSuccess("✅ Permissões concedidas!")
            } else {
                showError("Erro", "Permissões negadas!\nPrecisamos de acesso ao armazenamento para selecionar arquivos.")
            }
        }
    }

    /**
     * Abre o file picker para áudio
     */
    private fun openAudioPicker() {
        val intent = FilePickerHelper.openAudioPicker(this)
        startActivityForResult(intent, REQUEST_CODE_AUDIO)
    }

    /**
     * Abre o file picker para vídeo
     */
    private fun openVideoPicker() {
        val intent = FilePickerHelper.openVideoPicker(this)
        startActivityForResult(intent, REQUEST_CODE_VIDEO)
    }

    /**
     * Processa o resultado da seleção de arquivo
     */
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK || data == null) {
            return
        }

        val uri = data.data ?: return

        when (requestCode) {
            REQUEST_CODE_AUDIO -> {
                handleAudioSelected(uri)
            }
            REQUEST_CODE_VIDEO -> {
                handleVideoSelected(uri)
            }
        }
    }

    /**
     * Processa áudio selecionado
     */
    private fun handleAudioSelected(uri: Uri) {
        val fileName = FilePickerHelper.getFileName(this, uri)

        // Validar se é um áudio válido
        if (!FilePickerHelper.isValidAudio(fileName)) {
            showError("Erro", "Formato de áudio não suportado!\nFormatos aceitos: MP3, WAV, OGG, M4A, AAC, FLAC, WMA")
            return
        }

        // Verificar tamanho do arquivo (máximo 100MB)
        val fileSizeInMB = FilePickerHelper.getFileSizeInMB(this, uri)
        if (fileSizeInMB > 100) {
            showError("Erro", "Arquivo muito grande!\nTamanho máximo: 100MB\nTamanho do arquivo: ${String.format("%.2f", fileSizeInMB)}MB")
            return
        }

        // Salvar informações do arquivo
        selectedFileUri = uri
        selectedFileName = fileName
        selectedFileType = "audio"

        // Iniciar transcrição
        startTranscription()
    }

    /**
     * Processa vídeo selecionado
     */
    private fun handleVideoSelected(uri: Uri) {
        val fileName = FilePickerHelper.getFileName(this, uri)

        // Validar se é um vídeo válido
        if (!FilePickerHelper.isValidVideo(fileName)) {
            showError("Erro", "Formato de vídeo não suportado!\nFormatos aceitos: MP4, AVI, MOV, MKV, FLV, WMV, WEBM, 3GP")
            return
        }

        // Verificar tamanho do arquivo (máximo 500MB)
        val fileSizeInMB = FilePickerHelper.getFileSizeInMB(this, uri)
        if (fileSizeInMB > 500) {
            showError("Erro", "Arquivo muito grande!\nTamanho máximo: 500MB\nTamanho do arquivo: ${String.format("%.2f", fileSizeInMB)}MB")
            return
        }

        // Salvar informações do arquivo
        selectedFileUri = uri
        selectedFileName = fileName
        selectedFileType = "video"

        // Iniciar transcrição
        startTranscription()
    }

    /**
     * Inicia a transcrição
     */
    private fun startTranscription() {
        if (selectedFileUri == null) {
            showError("Erro", "Nenhum arquivo selecionado!")
            return
        }

        binding.tvTranscription.text = "📁 Arquivo: $selectedFileName\n\n⏳ Iniciando transcrição..."
        binding.btnDownloadPdf.isEnabled = false

        // Chamar ViewModel para transcrever
        viewModel.transcribeFile(selectedFileUri!!, "pt")
    }

    /**
     * Faz download do PDF
     */
    private fun downloadPDF() {
        if (selectedFileName.isEmpty() || viewModel.getCurrentTranscription().isEmpty()) {
            showError("Erro", "Nenhum arquivo foi transcrito ainda!")
            return
        }

        try {
            val transcription = viewModel.getCurrentTranscription()
            val pdfFile: File? = PdfGenerator.generatePdf(this, selectedFileName, transcription)

            if (pdfFile != null) {
                showSuccess("✅ PDF gerado com sucesso!")

                // Mostrar opções: Compartilhar ou Abrir
                AlertDialog.Builder(this)
                    .setTitle("PDF Gerado")
                    .setMessage("Arquivo: ${pdfFile.name}\n\nO que deseja fazer?")
                    .setPositiveButton("Compartilhar") { _, _ ->
                        ShareHelper.sharePdf(this, pdfFile)
                    }
                    .setNegativeButton("Abrir") { _, _ ->
                        ShareHelper.openPdf(this, pdfFile)
                    }
                    .setNeutralButton("Cancelar", null)
                    .show()
            } else {
                showError("Erro", "Falha ao gerar PDF: Arquivo PDF é nulo.")
            }
        } catch (e: Exception) {
            showError("Erro", "Erro ao gerar PDF: ${e.message}")
        }
    }

    /**
     * Exibe mensagem de sucesso
     */
    private fun showSuccess(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    /**
     * Exibe mensagem de erro
     */
    private fun showError(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    /**
     * Mostra diálogo de confirmação para sair
     */
    private fun showExitConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Sair do App")
            .setMessage("Tem certeza que deseja sair?")
            .setPositiveButton("Sim") { _, _ ->
                NavigationManager.exitApp(this)
            }
            .setNegativeButton("Não", null)
            .show()
    }

    /**
     * Ao pressionar botão voltar do sistema, volta para WelcomeActivity
     */
    override fun onSupportNavigateUp(): Boolean {
        NavigationManager.navigateToWelcome(this)
        return true
    }
}