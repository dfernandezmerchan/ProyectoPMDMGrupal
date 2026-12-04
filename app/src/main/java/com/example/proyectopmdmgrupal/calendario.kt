package com.example.proyectopmdmgrupal
import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class calendario : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_calendario)
        val tarjeta = findViewById<androidx.cardview.widget.CardView>(R.id.tarjetaEvento)
        val tituloEvento = findViewById<TextView>(R.id.tituloEvento)
        val descripcionEvento = findViewById<TextView>(R.id.descripcionEvento)


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Lista de los días del calendario
        val dias = listOf(
            R.id.dia1, R.id.dia2, R.id.dia3, R.id.dia4, R.id.dia5,
            R.id.dia6, R.id.dia7, R.id.dia8, R.id.dia9, R.id.dia10,
            R.id.dia11, R.id.dia12, R.id.dia13, R.id.dia14, R.id.dia15,
            R.id.dia16, R.id.dia17, R.id.dia18, R.id.dia19, R.id.dia20,
            R.id.dia21, R.id.dia22, R.id.dia23, R.id.dia24, R.id.dia25,
            R.id.dia26, R.id.dia27, R.id.dia28, R.id.dia29, R.id.dia30
        )

        // Recorremos todos los días


        for (id in dias) {

            val dia = findViewById<TextView>(id)


            dia.setOnClickListener {

                // Quitamos la selección anterior
                for (otroId in dias) {
                    val otroDia = findViewById<TextView>(otroId)
                    otroDia.background = null
                    otroDia.setTextColor(Color.BLACK)
                }

                // Seleccionamos el día pulsado
                dia.setBackgroundResource(R.drawable.dia_seleccionado)
                dia.setTextColor(Color.WHITE)

                // Comprobamos si tiene algún evento
                when (id) {

                    R.id.dia5 -> {
                        tarjeta.visibility = android.view.View.VISIBLE
                        tituloEvento.text = "Reunión de grupo"
                        descripcionEvento.text = "Reunión para organizar las actividades."
                    }

                    R.id.dia10 -> {
                        tarjeta.visibility = android.view.View.VISIBLE
                        tituloEvento.text = "Entrega del proyecto"
                        descripcionEvento.text = "Fecha límite para entregar el proyecto."
                    }

                    R.id.dia15 -> {
                        tarjeta.visibility = android.view.View.VISIBLE
                        tituloEvento.text = "Examen"
                        descripcionEvento.text = "Examen de programación."
                    }

                    else -> {
                        tarjeta.visibility = android.view.View.GONE
                    }
                }

                val evento = when (id) {
                    R.id.dia5 -> "Reunión de grupo"
                    R.id.dia10 -> "Entrega del proyecto"
                    R.id.dia15 -> "Examen"
                    else -> "No hay eventos para este día"
                }

            }


        }


    }
}
