package com.example.proyectopmdmgrupal

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.proyectopmdmgrupal.data.EventoRepository
import com.example.proyectopmdmgrupal.data.JsonManager
import com.example.proyectopmdmgrupal.model.Evento

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        val jsonManager = JsonManager(this)

        jsonManager.crearArchivoInicial()

        val eventos = jsonManager.leerEventos()

        val evento = Evento(
            1,
            "Concierto",
            "Concierto de prueba",
            "2026-12-10",
            "2026-12-10",
            "18:00",
            "20:00",
            "Auditorio",
            "Calle Mayor",
            "Sevilla",
            "Música"
        )

        val repository = EventoRepository(this)

        repository.crearEvento(evento)

        val eventosGuardados = repository.listarEventos()

        Log.d("EVENTOS", "Eventos guardados: $eventosGuardados")

    }




}