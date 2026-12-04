package com.example.proyectopmdmgrupal

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Adaptador de la lista de eventos de la pantalla de inicio.
// Se encarga de crear cada tarjeta y rellenarla con los datos de su evento.
class EventoAdapter(private val eventos: List<Evento_tarjeta>) :
    RecyclerView.Adapter<EventoAdapter.EventoViewHolder>() {

    // Guardo las vistas de una tarjeta para no tener que buscarlas cada vez
    class EventoViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val tvDestacado: TextView = vista.findViewById(R.id.tvDestacado)
        val tvTitulo: TextView = vista.findViewById(R.id.tvTitulo)
        val tvFechaHora: TextView = vista.findViewById(R.id.tvFechaHora)
        val tvEmoji: TextView = vista.findViewById(R.id.tvEmoji)
        val tvInteresados: TextView = vista.findViewById(R.id.tvInteresados)
        val tvAsistentes: TextView = vista.findViewById(R.id.tvAsistentes)
        val btnVerMas: Button = vista.findViewById(R.id.btnVerMas)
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
        holder.tvFechaHora.text = "📅 ${evento.fecha}     ⏰ ${evento.hora}"
        holder.tvEmoji.text = evento.emoji
        holder.tvInteresados.text = "❤️ ${evento.interesados} interesados"
        holder.tvAsistentes.text = "👥 ${evento.asistentes} asistirán"

        // La etiqueta "Destacado" solo la enseño si el evento es destacado
        holder.tvDestacado.visibility = if (evento.destacado) View.VISIBLE else View.GONE

        // Al pulsar la tarjeta abro la pantalla de detalle.
        // Le paso todos los datos del evento con putExtra.
        holder.itemView.setOnClickListener {
            val intent = Intent(it.context, DetalleEventoActivity::class.java)
            intent.putExtra("titulo", evento.titulo)
            intent.putExtra("emoji", evento.emoji)
            intent.putExtra("interesados", evento.interesados)
            intent.putExtra("asistentes", evento.asistentes)
            intent.putExtra("fecha", evento.fecha)
            intent.putExtra("hora", evento.hora)
            intent.putExtra("lugar", evento.lugar)
            intent.putExtra("categoria", evento.categoria)
            intent.putExtra("descripcion", evento.descripcion)
            intent.putExtra("requisitos", evento.requisitos)
            it.context.startActivity(intent)
        }

        // El botón "Ver más" hace lo mismo que pulsar la tarjeta
        holder.btnVerMas.setOnClickListener {
            holder.itemView.performClick()
        }
    }

    // Número de tarjetas que hay que mostrar
    override fun getItemCount(): Int = eventos.size
}