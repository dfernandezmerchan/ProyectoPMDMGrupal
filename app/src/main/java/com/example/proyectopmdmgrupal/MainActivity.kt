package com.example.proyectopmdmgrupal

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectopmdmgrupal.adapter.EventoAdapter
import com.example.proyectopmdmgrupal.model.Evento

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Lista de eventos
        val eventos = listOf(
            Evento("🔬 Feria de Ciencias", "30 SEP · 9:00 - 13:00"),
            Evento("⚽ Torneo de Fútbol Sala", "5 OCT · 16:00 - 19:00"),
            Evento("🎵 Concierto de Navidad", "18 DIC · 18:00 - 20:00")
        )

        // Mostrar la lista en pantalla
        val rvEventos = findViewById<RecyclerView>(R.id.rvEventos)
        rvEventos.layoutManager = LinearLayoutManager(this)
        rvEventos.adapter = EventoAdapter(eventos)
    }
}