package com.example.proyectopmdmgrupal

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class EventoAdapter(private val eventos: List<Evento_tarjeta>) :
    RecyclerView.Adapter<EventoAdapter.EventoViewHolder>() {

    class EventoViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val tvDestacado: TextView = vista.findViewById(R.id.tvDestacado)
        val tvTitulo: TextView = vista.findViewById(R.id.tvTitulo)
        val tvFechaHora: TextView = vista.findViewById(R.id.tvFechaHora)
        val tvEmoji: TextView = vista.findViewById(R.id.tvEmoji)
        val tvInteresados: TextView = vista.findViewById(R.id.tvInteresados)
        val tvAsistentes: TextView = vista.findViewById(R.id.tvAsistentes)
        val btnVerMas: Button = vista.findViewById(R.id.btnVerMas)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventoViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_evento, parent, false)
        return EventoViewHolder(vista)
    }

    override fun onBindViewHolder(holder: EventoViewHolder, position: Int) {
        val evento = eventos[position]

        holder.tvTitulo.text = evento.titulo
        holder.tvFechaHora.text = "📅 ${evento.fecha}     ⏰ ${evento.hora}"
        holder.tvEmoji.text = evento.emoji
        holder.tvInteresados.text = "❤️ ${evento.interesados} interesados"
        holder.tvAsistentes.text = "👥 ${evento.asistentes} asistirán"

        holder.tvDestacado.visibility = if (evento.destacado) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener {
            val intent = Intent(it.context, DetalleEventoActivity::class.java)
            intent.putExtra("titulo", evento.titulo)
            intent.putExtra("emoji", evento.emoji)
            intent.putExtra("interesados", evento.interesados)
            intent.putExtra("asistentes", evento.asistentes)
            it.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = eventos.size
}