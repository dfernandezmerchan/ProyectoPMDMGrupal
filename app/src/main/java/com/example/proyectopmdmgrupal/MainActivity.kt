package com.example.proyectopmdmgrupal

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Pongo el saludo en la cabecera
        Cabecera.configurar(this, "Hola! USER")

        // Lista de eventos
        val eventoTarjetas = listOf(
            Evento_tarjeta("Feria de Ciencias 2026", "30 SEP", "9:00 - 13:00", "🔬", 150, 82, destacado = true),
            Evento_tarjeta("Torneo de Fútbol Sala", "5 OCT", "16:00 - 19:00", "⚽", 64, 40),
            Evento_tarjeta("Concierto de Navidad", "18 DIC", "18:00 - 20:00", "🎵", 210, 120, destacado = true)
        )

        // Mostrar la lista en pantalla
        val rvEventos = findViewById<RecyclerView>(R.id.rvEventos)
        rvEventos.layoutManager = LinearLayoutManager(this)
        rvEventos.adapter = EventoAdapter(eventoTarjetas)
    }
}