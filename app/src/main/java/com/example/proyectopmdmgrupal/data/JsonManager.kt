package com.example.proyectopmdmgrupal.data

import android.content.Context
import com.example.proyectopmdmgrupal.model.Evento
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

//Nos permite acceder a los recursos y archivos de nuestra aplicación
// incluido el JSON donde guardaremos los eventos.
class JsonManager(private val context: Context) {

    init {
        crearArchivoInicial()
    }

    fun crearArchivoInicial() {

        //File localiza el archivo en el almacenamiento interno
        val archivo = java.io.File(context.filesDir, "eventos.json")

        //comprueba si existe el archivo
        if (!archivo.exists()) {
            //abre el json inicial
            context.assets.open("eventos.json").use { entrada ->

                java.io.FileOutputStream(archivo).use { salida ->
                    //copia su contenido al almacenamiento interno
                    entrada.copyTo(salida)

                }
            }
        }
    }

    //crea una lista de objetos tipo evento que son rellenados con contenido del json
    fun leerEventos(): MutableList<Evento> {





        //creamos una lista a la que le vamos a meter objetos tipo eventos
        val listaEventos = mutableListOf<Evento>()

        //busca el archivo json de los eventos en la carpeta interna de nuestra app
        //que es context.filesDir
        val archivo = File(context.filesDir, "eventos.json")

        //leemos el contenido del archivo
        val contenido = archivo.readText()



        //el contenido es simplemente texto
        //con JSONArray lo interpretamos como una lista de elementos json
        val jsonArray = JSONArray(contenido)

        //recorremos los elementos
        //jsonArray.length() nos dice cuantos elementos hay
        for (i in 0 until jsonArray.length()) {

            //por cada vuelta del for obtenemos un onjeto json
            val objeto = jsonArray.getJSONObject(i)

            //convertimos el json en nuestro objeto evento
            val evento = Evento(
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
            )
            //añadimos el evento a nuestra lista de eventos
            listaEventos.add(evento)
        }
        //la devolvemos
        return listaEventos
    }

    fun obtenerEventosPorFecha(fecha: String): List<Evento> {

        // Obtenemos todos los eventos del JSON
        val eventos = leerEventos()

        // Creamos una lista con los eventos de ese día
        val eventosDelDia = mutableListOf<Evento>()

        // Recorremos todos los eventos
        for (evento in eventos) {

            // Comprobamos si la fecha coincide
            if (evento.fechaInicio == fecha) {
                eventosDelDia.add(evento)
            }
        }

        // Devolvemos los eventos encontrados
        return eventosDelDia
    }


    //recibe por parametros una lista de eventos
    fun guardarEventos(eventos: List<Evento>) {

        //crea un jsonarray vacio
        val jsonArray = JSONArray()

        //recorremos la lista de eventos
        for (evento in eventos) {

            //por cada evento crea un objeto
            val objeto = JSONObject()

            //introduce los datos del objeto con el put
            objeto.put("id", evento.id)
            objeto.put("titulo", evento.titulo)
            objeto.put("descripcion", evento.descripcion)
            objeto.put("fechaInicio", evento.fechaInicio)
            objeto.put("fechaFin", evento.fechaFin)
            objeto.put("horaInicio", evento.horaInicio)
            objeto.put("horaFin", evento.horaFin)
            objeto.put("nombreLugar", evento.nombreLugar)
            objeto.put("direccion", evento.direccion)
            objeto.put("ciudad", evento.ciudad)
            objeto.put("categoria", evento.categoria)

            //añade cada objeto al array
            jsonArray.put(objeto)
        }

        //escribe el resultado en el json
        val archivo = java.io.File(context.filesDir, "eventos.json")
        archivo.writeText(jsonArray.toString())
    }



}