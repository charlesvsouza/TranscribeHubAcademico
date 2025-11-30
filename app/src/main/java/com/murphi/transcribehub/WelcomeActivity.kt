package com.murphi.transcribehub

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class WelcomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        setupUI()
    }

    private fun setupUI() {
        // Botão Iniciar
        val btnStart = findViewById<Button>(R.id.btn_start)
        btnStart?.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // Botão Histórico
        val btnHistory = findViewById<Button>(R.id.btn_history)
        btnHistory?.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        // Botão Sair
        val btnExit = findViewById<Button>(R.id.btn_exit)
        btnExit?.setOnClickListener {
            finishAffinity()
        }
    }
}