package com.murphi.transcribehub

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.murphi.transcribehub.viewmodel.TranscriptionViewModel

class HistoryActivity : AppCompatActivity() {

    private lateinit var viewModel: TranscriptionViewModel
    private lateinit var rvHistory: RecyclerView
    private lateinit var tvEmptyHistory: TextView
    private lateinit var tvTotalTranscriptions: TextView
    private lateinit var tvTotalTime: TextView
    private lateinit var btnBack: ImageButton
    private lateinit var btnClearHistory: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        // Inicializar ViewModel
        viewModel = ViewModelProvider(this).get(TranscriptionViewModel::class.java)

        // Inicializar views
        rvHistory = findViewById(R.id.rv_history)
        tvEmptyHistory = findViewById(R.id.tv_empty_history)
        tvTotalTranscriptions = findViewById(R.id.tv_total_transcriptions)
        tvTotalTime = findViewById(R.id.tv_total_time)
        btnBack = findViewById(R.id.btn_back)
        btnClearHistory = findViewById(R.id.btn_clear_history)

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        // Configurar RecyclerView
        rvHistory.layoutManager = LinearLayoutManager(this)

        // Botão Voltar
        btnBack.setOnClickListener {
            NavigationManager.navigateToWelcome(this)
        }

        // Botão Limpar Histórico
        btnClearHistory.setOnClickListener {
            showClearConfirmation()
        }
    }

    private fun observeViewModel() {
        viewModel.history.observe(this) { historyList ->
            if (historyList.isEmpty()) {
                rvHistory.visibility = View.GONE
                tvEmptyHistory.visibility = View.VISIBLE
            } else {
                rvHistory.visibility = View.VISIBLE
                tvEmptyHistory.visibility = View.GONE

                val adapter = HistoryAdapter(
                    historyList,
                    onItemClick = { item ->
                        showTranscriptionDetails(item)
                    },
                    onDeleteClick = { item ->
                        showDeleteConfirmation(item)
                    }
                )
                rvHistory.adapter = adapter
            }
        }

        viewModel.statistics.observe(this) { stats ->
            val totalTranscriptions = stats["totalTranscriptions"] as? Int ?: 0
            val totalTime = stats["totalProcessingTime"] as? Long ?: 0

            tvTotalTranscriptions.text = totalTranscriptions.toString()
            tvTotalTime.text = formatTime(totalTime)
        }
    }

    private fun showTranscriptionDetails(item: com.murphi.transcribehub.models.TranscriptionHistory) {
        AlertDialog.Builder(this)
            .setTitle(item.fileName)
            .setMessage(
                "📅 Data: ${item.getFormattedDate()}\n" +
                        "💾 Tamanho: ${item.getFormattedSize()}\n" +
                        "🗣️ Idioma: ${item.languageCode}\n" +
                        "📝 Transcrição:\n\n${item.transcription}"
            )
            .setPositiveButton("Copiar") { _, _ ->
                copyToClipboard(item.transcription)
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun showDeleteConfirmation(item: com.murphi.transcribehub.models.TranscriptionHistory) {
        AlertDialog.Builder(this)
            .setTitle("Deletar Transcrição")
            .setMessage("Tem certeza que deseja deletar '${item.fileName}'?")
            .setPositiveButton("Deletar") { _, _ ->
                viewModel.deleteFromHistory(item.id)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun showClearConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Limpar Histórico")
            .setMessage("Tem certeza que deseja deletar TODO o histórico?")
            .setPositiveButton("Deletar") { _, _ ->
                viewModel.clearHistory()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clip = android.content.ClipData.newPlainText("Transcrição", text)
        clipboard.setPrimaryClip(clip)
        android.widget.Toast.makeText(this, "✅ Copiado para a área de transferência!", android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun formatTime(seconds: Long): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        return "${hours}h ${minutes}m"
    }

    override fun onSupportNavigateUp(): Boolean {
        NavigationManager.navigateToWelcome(this)
        return true
    }
}