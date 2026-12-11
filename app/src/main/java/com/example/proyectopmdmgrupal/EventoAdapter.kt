package com.example.proyectopmdmgrupal

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectopmdmgrupal.model.Evento
import android.widget.PopupMenu
import androidx.appcompat.app.AlertDialog
import com.example.proyectopmdmgrupal.model.Categoria

// Adaptador de la lista de eventos de la pantalla de inicio.
// Ahora usa los eventos del JSON (clase Evento), que tienen cada uno su id.
class EventoAdapter(
    private val eventos: MutableList<Evento>,
    private val onEliminar: (Int) -> Unit
) : RecyclerView.Adapter<EventoAdapter.EventoViewHolder>() {

    // Guardo las vistas de una tarjeta para no tener que buscarlas cada vez
    class EventoViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val tvDestacado: TextView = vista.findViewById(R.id.tvDestacado)
        val tvTitulo: TextView = vista.findViewById(R.id.tvTitulo)
        val tvFechaHora: TextView = vista.findViewById(R.id.tvFechaHora)
        val tvEmoji: TextView = vista.findViewById(R.id.tvEmoji)
        val tvInteresados: TextView = vista.findViewById(R.id.tvInteresados)
        val tvAsistentes: TextView = vista.findViewById(R.id.tvAsistentes)
        val btnVerMas: Button = vista.findViewById(R.id.btnVerMas)
        val tvOpciones: TextView = vista.findViewById(R.id.tvOpciones)
    }

    // Creo una tarjeta vacía a partir del diseño item_evento.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventoViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_evento, parent, false)
        return EventoViewHolder(vista)
    }

    // Relleno la tarjeta con los datos del evento que toca
    override fun onBindViewHolder(holder: EventoViewHolder, position: Int) {
        val evento = eventos[position]

        holder.tvTitulo.text = evento.titulo
        holder.tvFechaHora.text = "📅 ${evento.fechaInicio}     ⏰ ${evento.horaInicio} - ${evento.horaFin}"
        holder.tvEmoji.text = emojiDeCategoria(evento.categoria)

        // En estos dos huecos pongo el lugar y la categoría
        holder.tvInteresados.text = "📍 ${evento.nombreLugar}"
        holder.tvAsistentes.text = "🏷️ ${evento.categoria}"

        // Los eventos del JSON no tienen "destacado", así que oculto la etiqueta
        holder.tvDestacado.visibility = View.GONE

        // Al pulsar la tarjeta abro el detalle y SOLO le paso el id.
        // El detalle ya buscará el evento entero con ese id.
        holder.itemView.setOnClickListener {
            val intent = Intent(it.context, DetalleEventoActivity::class.java)
            intent.putExtra("id", evento.id)
            it.context.startActivity(intent)
        }

        // El botón "Ver más" hace lo mismo que pulsar la tarjeta
        holder.btnVerMas.setOnClickListener {
            holder.itemView.performClick()
        }

        // Menú de opciones de la tarjeta
        holder.tvOpciones.setOnClickListener { vista ->

            val popup = PopupMenu(vista.context, vista)

            popup.menu.add("Editar evento")
            popup.menu.add("Eliminar evento")

            popup.setOnMenuItemClickListener { opcion ->

                when (opcion.title.toString()) {

                    "Editar evento" -> {

                        val intent = Intent(vista.context, CrearEventoActivity::class.java)

                        // Envío el ID del evento que quiero editar
                        intent.putExtra("idEvento", evento.id)

                        vista.context.startActivity(intent)
                    }

                    "Eliminar evento" -> {
                        AlertDialog.Builder(vista.context)
                            .setTitle("Eliminar evento")
                            .setMessage("¿Estás seguro de que quieres eliminar este evento?")
                            .setNegativeButton("Cancelar", null)
                            .setPositiveButton("Sí, eliminar") { _, _ ->

                                // Elimino el evento del JSON
                                onEliminar(evento.id)

                                // Elimino la tarjeta de la lista
                                val posicion = eventos.indexOfFirst {
                                    it.id == evento.id
                                }

                                if (posicion != -1) {
                                    eventos.removeAt(posicion)
                                    notifyItemRemoved(posicion)
                                }
                            }
                            .show()
                    }
                }

                true
            }

            popup.show()
        }
    }

    // Número de tarjetas que hay que mostrar
    override fun getItemCount(): Int = eventos.size
}

// Devuelve un emoji según la categoría del evento.
// La pongo fuera de la clase para poder usarla también en el detalle.
// Lista de categorías disponibles.
val categorias = listOf(
    Categoria("Académico", "📚"),
    Categoria("Ciencias", "🔬"),
    Categoria("Deportivo", "⚽"),
    Categoria("Cultural", "🎭"),
    Categoria("Música", "🎵")
)

// Devuelve el emoji de la categoría correspondiente.
fun emojiDeCategoria(categoria: String): String {
    return categorias.find { it.nombre == categoria }?.emoji ?: "📌"
}