package com.example.proyectopmdmgrupal

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectopmdmgrupal.data.EventoRepository

class DetalleEventoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.evento_detalle)

        Cabecera.configurar(this, "Detalle del evento")

        val btnVolver = findViewById<ImageButton>(R.id.btnVolver)

        btnVolver.visibility = View.VISIBLE

        btnVolver.setOnClickListener {
            finish()
        }

        // Recojo el id que me manda la tarjeta (-1 si no llega ninguno)
        val id = intent.getIntExtra("id", -1)

        // Busco el evento en el JSON con ese id
        val evento = EventoRepository(this).buscarEventoPorId(id)

        // Si no existe, aviso y cierro la pantalla
        if (evento == null) {
            Toast.makeText(this, "No se ha encontrado el evento", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Relleno la pantalla con los datos del evento
        findViewById<TextView>(R.id.tvTitulo).text = evento.titulo
        findViewById<TextView>(R.id.tvEmoji).text = emojiDeCategoria(evento.categoria)
        findViewById<TextView>(R.id.tvCategoria).text = evento.categoria
        findViewById<TextView>(R.id.tvContadores).text = "👥 0 asistiré   ❤️ 0 me interesa"
        findViewById<TextView>(R.id.tvFecha).text = "📅 Fecha: ${evento.fechaInicio} al ${evento.fechaFin}"
        findViewById<TextView>(R.id.tvHora).text = "⏰ Horario: ${evento.horaInicio} - ${evento.horaFin}"
        findViewById<TextView>(R.id.tvLugar).text = "📍 Lugar: ${evento.nombreLugar}"
        findViewById<TextView>(R.id.tvDescripcion).text = evento.descripcion
        // En el hueco de requisitos pongo la dirección, que el JSON no tiene requisitos
        findViewById<TextView>(R.id.tvRequisitos).text = "${evento.direccion}, ${evento.ciudad}"

        // Botón "Me interesa": cambia el corazón al pulsarlo
        val btnInteresa = findViewById<Button>(R.id.btnInteresa)
        var meInteresa = false
        btnInteresa.setOnClickListener {
            meInteresa = !meInteresa
            btnInteresa.text = if (meInteresa) "❤️ Me interesa" else "🤍 Me interesa"
        }

        // Botón "Asistir": pide confirmación con un AlertDialog
        val btnAsistir = findViewById<Button>(R.id.btnAsistir)
        btnAsistir.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Confirmar asistencia")
                .setMessage("¿Quieres apuntarte a ${evento.titulo}?")
                .setPositiveButton("Sí") { _, _ ->
                    btnAsistir.text = "✅ Apuntado"
                    Toast.makeText(this, "Te has apuntado", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("No", null)
                .show()
        }
    }
}