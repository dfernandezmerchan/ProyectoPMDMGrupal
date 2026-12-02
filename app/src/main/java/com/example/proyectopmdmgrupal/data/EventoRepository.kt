package com.example.proyectopmdmgrupal.data

import android.content.Context
import com.example.proyectopmdmgrupal.model.Evento

class EventoRepository(context: Context) {

    private val jsonManager = JsonManager(context)

    private val eventos = jsonManager.leerEventos()

//    Cuando creamos un objeto EventoRepository:
//    1. Se crea el JsonManager.
//    2. Se ejecuta leerEventos().
//    3. Se leen los eventos del archivo JSON.
//    4. Se guardan en la lista eventos

    fun listarEventos(): List<Evento> {
        return eventos
    }

    fun buscarEventoPorId(id: Int): Evento? {

        return eventos.find { it.id == id }

    }

    fun crearEvento(evento: Evento) {

        eventos.add(evento)

        jsonManager.guardarEventos(eventos)
    }

    fun actualizarEvento(eventoNuevo: Evento) {

        val posicion = eventos.indexOfFirst { it.id == eventoNuevo.id }

        if (posicion != -1) {

            eventos[posicion] = eventoNuevo

            jsonManager.guardarEventos(eventos)
        }
    }

    fun eliminarEvento(id: Int) {

        val evento = buscarEventoPorId(id)

        if (evento != null) {

            eventos.remove(evento)

            jsonManager.guardarEventos(eventos)
        }
    }



}