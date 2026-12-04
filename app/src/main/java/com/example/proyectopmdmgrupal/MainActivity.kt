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

        val repository = EventoRepository(this)

        val eventoPrueba = Evento(
            id = 0,
            titulo = "hola",
            descripcion = "Evento de prueba",
            fechaInicio = "2026-02-28",
            fechaFin = "2026-03-01",
            horaInicio = "10:00",
            horaFin = "12:00",
            nombreLugar = "Centro",
            direccion = "Calle Mayor",
            ciudad = "Sevilla",
            categoria = "Cultura"
        )
        val lista = repository.listarEventos()
        Log.d("LISTA_EVENTOS", "Número de eventos: ${lista.size}")
        for (evento in lista) {

            Log.d("LISTA_EVENTOS", "-------------------------")
            Log.d("LISTA_EVENTOS", "ID: ${evento.id}")
            Log.d("LISTA_EVENTOS", "Título: ${evento.titulo}")
            Log.d("LISTA_EVENTOS", "Descripción: ${evento.descripcion}")
            Log.d("LISTA_EVENTOS", "Fecha: ${evento.fechaInicio}")
            Log.d("LISTA_EVENTOS", "Hora: ${evento.horaInicio}")
            Log.d("LISTA_EVENTOS", "Lugar: ${evento.nombreLugar}")
            Log.d("LISTA_EVENTOS", "Ciudad: ${evento.ciudad}")
            Log.d("LISTA_EVENTOS", "Categoría: ${evento.categoria}")
        }

        //repository.crearEvento(eventoPrueba)

    }




}