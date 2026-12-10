package com.example.proyectopmdmgrupal.data

import com.example.proyectopmdmgrupal.model.Evento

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

        if (evento.fechaFin < evento.fechaInicio) {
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

    // Comprueba que la hora tenga un formato correcto
    fun validarFormatoHora(hora: String): Boolean {

        val partes = hora.split(":")

        if (partes.size != 2) {
            return false
        }

        val horas = partes[0].toIntOrNull()
        val minutos = partes[1].toIntOrNull()

        if (horas == null || minutos == null) {
            return false
        }

        if (horas < 0 || horas > 23) {
            return false
        }

        if (minutos < 0 || minutos > 59) {
            return false
        }

        return true
    }

    // Comprueba que la fecha tenga un formato correcto
    fun validarFormatoFecha(fecha: String): Boolean {

        val partes = fecha.split("-")

        if (partes.size != 3) {
            return false
        }

        val anio = partes[0].toIntOrNull()
        val mes = partes[1].toIntOrNull()
        val dia = partes[2].toIntOrNull()

        if (anio == null || mes == null || dia == null) {
            return false
        }

        if (mes < 1 || mes > 12) {
            return false
        }

        if (dia < 1 || dia > 31) {
            return false
        }

        // Comprueba que el día exista realmente en ese mes
        val fechaCorrecta = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT)
        fechaCorrecta.isLenient = false

        return try {
            fechaCorrecta.parse(fecha) != null
        } catch (e: Exception) {
            false
        }
    }

    // Comprueba que el evento no empiece en una fecha pasada
    fun validarFechaPasada(evento: Evento): Boolean {

        val fechaActual = java.text.SimpleDateFormat(
            "yyyy-MM-dd",
            java.util.Locale.ROOT
        ).format(java.util.Date())

        if (evento.fechaInicio < fechaActual) {
            return false
        }

        return true
    }

    // Comprueba que no exista otro evento igual
    fun validarEventoDuplicado(evento: Evento, eventos: List<Evento>): Boolean {

        for (eventoExistente in eventos) {

            if (eventoExistente.id != evento.id &&
                eventoExistente.titulo.equals(evento.titulo, ignoreCase = true) &&
                eventoExistente.fechaInicio == evento.fechaInicio &&
                eventoExistente.horaInicio == evento.horaInicio) {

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

        if (!validarFormatoHora(evento.horaInicio)) {
            return false
        }

        if (!validarFormatoHora(evento.horaFin)) {
            return false
        }

        if (!validarFormatoFecha(evento.fechaInicio)) {
            return false
        }

        if (!validarFormatoFecha(evento.fechaFin)) {
            return false
        }

        if (!validarFechaPasada(evento)) {
            return false
        }



        return true
    }
}