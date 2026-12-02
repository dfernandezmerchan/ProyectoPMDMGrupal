package com.example.proyectopmdmgrupal.data;

import android.content.Context;


import com.example.proyectopmdmgrupal.model.Evento;

import java.util.ArrayList;

public class EventoRepository {

    private JsonManager jsonManager;
    private ArrayList<Evento> eventos;

    //constructor
    public EventoRepository(Context context) {

        jsonManager = new JsonManager(context);

        jsonManager.crearArchivoInicial();

        eventos = jsonManager.leerEventos();
    }

    //crear un evento
    //recibe un objeto evento
    public void crearEvento(Evento evento) {

        int nuevoId = 1;

        // Buscamos el ID más alto de los eventos existentes
        for (Evento e : eventos) {

            if (e.getId() >= nuevoId) {
                nuevoId = e.getId() + 1;
            }
        }

        // Asignamos el nuevo ID
        evento.setId(nuevoId);

        // Añadimos el evento y guardamos los cambios
        eventos.add(evento);

        jsonManager.guardarEventos(eventos);
    }

    //devuelve la lista de eventos que hemos cargado desde el json
    public ArrayList<Evento> listarEventos() {

        return eventos;
    }

    //busca eventos por id
    public Evento buscarEventoPorId(int id) {

        for (Evento evento : eventos) {

            if (evento.getId() == id) {
                return evento;
            }
        }

        return null;
    }
    public void actualizarEvento(Evento eventoActualizado) {

//    Busca en la lista un evento con el mismo ID.
        for (int i = 0; i < eventos.size(); i++) {

            if (eventos.get(i).getId() == eventoActualizado.getId()) {
                //Sustituye el evento antiguo por el actualizado.
                eventos.set(i, eventoActualizado);

                //    Guarda los cambios en el JSON.
                jsonManager.guardarEventos(eventos);
                //    Recibe el evento con los datos modificados.
                return;
            }
            //    Si no encuentra el evento no modifica nada.
        }
    }


//    Elimina un evento de la lista y guarda los cambios en el JSON.
    //Recibe el ID del evento que queremos eliminar.
    public void eliminarEvento(int id) {

        for (int i = 0; i < eventos.size(); i++) {
            //Busca ese evento en la lista
            if (eventos.get(i).getId() == id) {
                //Lo elimina si lo encuentra.
                eventos.remove(i);
                //Guarda la lista actualizada en el JSON.
                jsonManager.guardarEventos(eventos);

                return;
            }
        }
    }


}
