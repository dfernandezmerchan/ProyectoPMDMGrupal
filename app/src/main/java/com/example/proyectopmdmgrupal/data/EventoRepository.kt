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

        //esto es para que las id no se repitan
        val nuevoid = if (eventos.isEmpty()) {
            //si no hay ningun evento le pone de id 1 automaticamente al creado
            1
        } else {
            //pilla la mas grande y le suma uno al crear un evento
            eventos.maxOf { it.id } + 1
        }

        evento.id = nuevoid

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