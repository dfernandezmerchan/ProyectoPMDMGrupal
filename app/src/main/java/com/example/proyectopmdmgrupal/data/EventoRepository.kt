package com.example.proyectopmdmgrupal.data

import android.content.Context
import android.util.Log
import com.example.proyectopmdmgrupal.model.Evento

class EventoRepository(context: Context) {

    private val jsonManager = JsonManager(context)
    private val validaciones = EventoValidaciones()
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

    fun crearEvento(evento: Evento): Boolean {
        //si el evento se valida con las condiciones, entra dentro del if
        if (validaciones.validarEvento(evento)) {

            if (!validaciones.validarEventoDuplicado(evento, eventos)) {
                Log.d("VALIDACION", "Ya existe un evento con ese título, fecha y hora")
                return false
            }

            //esto es para que las id no se repitan
            val nuevoId = if (eventos.isEmpty()) {
                //si no hay ningun evento le pone de id 1 automaticamente al creado
                1
            } else {
                //pilla la mas grande y le suma uno al crear un evento
                eventos.maxOf { it.id } + 1
            }

            evento.id = nuevoId

            eventos.add(evento)

            jsonManager.guardarEventos(eventos)
            Log.d("CREACION", "Se ha creado el evento correctamente")

            return true

        } else {
            //si no se valida el json enviado salta este error en el log
            Log.d("VALIDACION", "El evento contiene datos incorrectos")
            return false
        }


    }

    fun actualizarEvento(eventoNuevo: Evento): Boolean {

        if (validaciones.validarEvento(eventoNuevo)) {

            val posicion = eventos.indexOfFirst { it.id == eventoNuevo.id }

            if (posicion != -1) {

                if (!validaciones.validarEventoDuplicado(eventoNuevo, eventos)) {
                    Log.d("VALIDACION", "Ya existe otro evento con ese título, fecha y hora")
                    return false
                }

                eventos[posicion] = eventoNuevo

                jsonManager.guardarEventos(eventos)

                return true

            } else {
                Log.d("VALIDACION", "No se ha encontrado el evento")
                return false
            }

        } else {
            Log.d("VALIDACION", "El evento contiene datos incorrectos")
            return false
        }
    }

    fun eliminarEvento(id: Int): Boolean {

        val evento = buscarEventoPorId(id)

        if (evento != null) {

            eventos.remove(evento)

            jsonManager.guardarEventos(eventos)

            return true

        } else {
            Log.d("VALIDACION", "No se ha encontrado el evento")
            return false
        }
    }



}