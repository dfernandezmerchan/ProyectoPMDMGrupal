package com.example.proyectopmdmgrupal.data;

import android.content.Context;

import com.example.proyectopmdmgrupal.model.Evento;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;

public class JsonManager {

    private Context context;

    public JsonManager(Context context) {
        this.context = context;
    }


    //comprueba si existe el archivo eventos.json en el almacenamiento interno.
    //Si no existe, copia el archivo inicial desde assets.
    //De esta forma podemos guardar y modificar los eventos sin perderlos al cerrar la aplicación.
    public void crearArchivoInicial() {

        File archivo = new File(context.getFilesDir(), "eventos.json");

        if (!archivo.exists()) {

            try {
                InputStream entrada = context.getAssets().open("eventos.json");
                OutputStream salida = new FileOutputStream(archivo);

                byte[] buffer = new byte[1024];
                int longitud;

                while ((longitud = entrada.read(buffer)) > 0) {
                    salida.write(buffer, 0, longitud);
                }

                entrada.close();
                salida.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


//     Lee los eventos guardados en el archivo JSON.
//     Convierte cada objeto JSON en un objeto Evento
//     y devuelve una lista con todos los eventos.

    public ArrayList<Evento> leerEventos() {

        ArrayList<Evento> eventos = new ArrayList<>();

        try {
            File archivo = new File(context.getFilesDir(), "eventos.json");

            FileReader lector = new FileReader(archivo);

            StringBuilder contenido = new StringBuilder();

            int caracter;

            while ((caracter = lector.read()) != -1) {
                contenido.append((char) caracter);
            }

            lector.close();

            JSONArray array = new JSONArray(contenido.toString());

            for (int i = 0; i < array.length(); i++) {

                JSONObject objeto = array.getJSONObject(i);

                Evento evento = new Evento(
                        objeto.getInt("id"),
                        objeto.getString("titulo"),
                        objeto.getString("descripcion"),
                        objeto.getString("fechaInicio"),
                        objeto.getString("fechaFin"),
                        objeto.getString("horaInicio"),
                        objeto.getString("horaFin"),
                        objeto.getString("nombreLugar"),
                        objeto.getString("direccion"),
                        objeto.getString("ciudad"),
                        objeto.getString("categoria")
                );

                eventos.add(evento);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return eventos;
    }

    //Guarda una lista de eventos en el archivo JSON.
    //Convierte cada evento en un objeto JSON y lo almacena.

    public void guardarEventos(ArrayList<Evento> eventos) {

        try {
            JSONArray array = new JSONArray();

            for (Evento evento : eventos) {

                JSONObject objeto = new JSONObject();

                objeto.put("id", evento.getId());
                objeto.put("titulo", evento.getTitulo());
                objeto.put("descripcion", evento.getDescripcion());
                objeto.put("fechaInicio", evento.getFechaInicio());
                objeto.put("fechaFin", evento.getFechaFin());
                objeto.put("horaInicio", evento.getHoraInicio());
                objeto.put("horaFin", evento.getHoraFin());
                objeto.put("nombreLugar", evento.getNombreLugar());
                objeto.put("direccion", evento.getDireccion());
                objeto.put("ciudad", evento.getCiudad());
                objeto.put("categoria", evento.getCategoria());

                array.put(objeto);
            }

            File archivo = new File(context.getFilesDir(), "eventos.json");

            FileWriter escritor = new FileWriter(archivo);

            escritor.write(array.toString(4));

            escritor.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
