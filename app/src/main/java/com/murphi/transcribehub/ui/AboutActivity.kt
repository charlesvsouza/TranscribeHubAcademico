package com.murphi.transcribehub.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageButton
import android.widget.TextView
import com.murphi.transcribehub.R
import com.murphi.transcribehub.NavigationManager

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        // Botão Voltar
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        btnBack.setOnClickListener {
            NavigationManager.navigateToMain(this)
        }

        // Textos informativos
        val tvAppName = findViewById<TextView>(R.id.tvAppName)
        val tvVersion = findViewById<TextView>(R.id.tvVersion)
        val tvAuthorName = findViewById<TextView>(R.id.tvAuthorName)
        val tvAuthorEmail = findViewById<TextView>(R.id.tvAuthorEmail)
        val tvAuthorGithub = findViewById<TextView>(R.id.tvAuthorGithub)
        val tvAppDescription = findViewById<TextView>(R.id.tvAppDescription)

        // Configurar textos
        tvAppName.text = "TranscribeHub"
        tvVersion.text = "Versão 1.0.0"
        tvAuthorName.text = "Charles Murphi"
        tvAuthorEmail.text = "charles@transcribehub.com"
        tvAuthorGithub.text = "github.com/charlesmurphi"
        tvAppDescription.text = "Aplicativo para transcrição de áudio e vídeo em texto usando inteligência artificial."
    }
}