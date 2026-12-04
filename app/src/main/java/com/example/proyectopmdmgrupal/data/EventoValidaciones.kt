package com.example.proyectopmdmgrupal.data

import com.example.proyectopmdmgrupal.model.Evento
import java.time.LocalDate

class EventoValidaciones {

    //valida que los campos esten rellenos
    fun validarCampos(evento: Evento): Boolean {

        if (evento.titulo.isBlank()) {
            return false
        }

        if (evento.descripcion.isBlank()) {
            return false
        }

        if (evento.fechaInicio.isBlank()) {
            return false
        }

        if (evento.fechaFin.isBlank()) {
            return false
        }

        if (evento.horaInicio.isBlank()) {
            return false
        }

        if (evento.horaFin.isBlank()) {
            return false
        }

        if (evento.nombreLugar.isBlank()) {
            return false
        }

        if (evento.ciudad.isBlank()) {
            return false
        }

        if (evento.categoria.isBlank()) {
            return false
        }

        return true
    }

    //valida que las fechas sigan el formato
    fun validarFechas(evento: Evento): Boolean {

        val fechaInicio = LocalDate.parse(evento.fechaInicio)
        val fechaFin = LocalDate.parse(evento.fechaFin)

        if (fechaFin.isBefore(fechaInicio)) {
            return false
        }

        return true
    }

    fun validarHoras(evento: Evento): Boolean {

        if (evento.fechaInicio == evento.fechaFin) {

            if (evento.horaFin <= evento.horaInicio) {
                return false
            }
        }

        return true
    }

    //valida un evento con todos los metodos anteriores
    fun validarEvento(evento: Evento): Boolean {

        if (!validarCampos(evento)) {
            return false
        }

        if (!validarFechas(evento)) {
            return false
        }

        if (!validarHoras(evento)) {
            return false
        }

        return true
    }
}