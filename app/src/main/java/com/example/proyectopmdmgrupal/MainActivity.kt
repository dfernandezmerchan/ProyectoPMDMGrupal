package com.example.proyectopmdmgrupal

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectopmdmgrupal.data.EventoRepository

class MainActivity : AppCompatActivity() {

    private lateinit var rvEventos: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Pongo el saludo en la cabecera
        Cabecera.configurar(this, "Hola! USER")

        // Activo el menú de abajo con "Inicio" marcado
        MenuInferior.configurar(this, R.id.inicio)

        // Preparo la lista (los datos los meto en onResume)
        rvEventos = findViewById(R.id.rvEventos)
        rvEventos.layoutManager = LinearLayoutManager(this)

        // Botón flotante: abre el formulario para crear un evento
        findViewById<android.view.View>(R.id.btnNuevoEvento).setOnClickListener {
            startActivity(Intent(this, CrearEventoActivity::class.java))
        }
    }

    // onResume se ejecuta cada vez que vuelvo a esta pantalla.
    // Así, si acabo de crear un evento, la lista ya sale actualizada.
    override fun onResume() {
        super.onResume()

        val repository = EventoRepository(this)
        val eventos = repository.listarEventos().toMutableList()

        rvEventos.adapter = EventoAdapter(eventos) { id ->

            // Elimino el evento del JSON
            repository.eliminarEvento(id)

        }
    }
}