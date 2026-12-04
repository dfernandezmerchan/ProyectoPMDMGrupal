package com.example.proyectopmdmgrupal

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetalleEventoActivity : AppCompatActivity() {

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.evento_detalle)

        val titulo = intent.getStringExtra("titulo")
        findViewById<TextView>(R.id.tvTitulo).text = "PRUEBA: $titulo"
        findViewById<TextView>(R.id.tvEmoji).text = intent.getStringExtra("emoji")

        val interesados = intent.getIntExtra("interesados", 0)
        val asistentes = intent.getIntExtra("asistentes", 0)
        findViewById<TextView>(R.id.tvContadores).text = "👥 $asistentes asistiré   ❤️ $interesados me interesa"
        findViewById<TextView>(R.id.tvFecha).text = "📅 Fecha: " + intent.getStringExtra("fecha")
        findViewById<TextView>(R.id.tvHora).text = "⏰ Horario: " + intent.getStringExtra("hora")
        findViewById<TextView>(R.id.tvLugar).text = "📍 Lugar: " + intent.getStringExtra("lugar")

        findViewById<TextView>(R.id.btnVolver).setOnClickListener {
            finish()
        }
    }
}