package com.example.proyectopmdmgrupal.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectopmdmgrupal.R
import com.example.proyectopmdmgrupal.model.Evento

class EventoAdapter(private val eventos: List<Evento>) : //recibe la lista de los eventos
    RecyclerView.Adapter<EventoAdapter.EventoViewHolder>() {

    //Busca en la tarjeta los huecos del título y de la fecha. Los busca una sola vez y los guarda.
    class EventoViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val tvTitulo: TextView = vista.findViewById(R.id.tvTitulo) //tanto como la variable titulo y fecha si quieres añadir algo mas
        val tvFecha: TextView = vista.findViewById(R.id.tvFecha)
    }

    //aqui se crea una tarjeta en blanco
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventoViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_evento, parent, false)
        return EventoViewHolder(vista)
    }

    //escribe los datos en la tarjeta
    override fun onBindViewHolder(holder: EventoViewHolder, position: Int) {
        holder.tvTitulo.text = eventos[position].titulo
        holder.tvFecha.text = eventos[position].fecha
    }

    override fun getItemCount(): Int = eventos.size
}