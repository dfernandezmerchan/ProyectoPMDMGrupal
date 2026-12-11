package com.example.proyectopmdmgrupal

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectopmdmgrupal.data.EventoRepository
import com.google.android.material.tabs.TabLayout
import java.time.LocalDate
import android.widget.EditText
import android.text.TextWatcher
import android.text.Editable

class MainActivity : AppCompatActivity() {

    private lateinit var rvEventos: RecyclerView
    private var pestañaSeleccionada = 0
    private var textoBusqueda = ""

    //Iniciador para Permisos
    private val gestorPermisos = Permisos(this)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        //Accion gestion permisos
        gestorPermisos.verificarYSolicitar()

        // Pongo el saludo en la cabecera
        Cabecera.configurar(this, "Hola! USER")

        // Activo el menú de abajo con "Inicio" marcado
        MenuInferior.configurar(this, R.id.inicio)

        // Preparo la lista (los datos los meto en onResume)
        rvEventos = findViewById(R.id.rvEventos)
        rvEventos.layoutManager = LinearLayoutManager(this)

        val tabs = findViewById<TabLayout>(R.id.tabs)

        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {

            override fun onTabSelected(tab: TabLayout.Tab) {
                pestañaSeleccionada = tab.position
                cargarEventos()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {
            }

            override fun onTabReselected(tab: TabLayout.Tab) {
            }
        })

        val etBuscar = findViewById<EditText>(R.id.etBuscar)

        etBuscar.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                textoBusqueda = s.toString()
                cargarEventos()
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        // Selecciono inicialmente la pestaña de próximos eventos
        tabs.getTabAt(0)?.select()

        // Cargo los eventos con el filtro inicial
        pestañaSeleccionada = 0
        cargarEventos()


        // Botón flotante: abre el formulario para crear un evento
        findViewById<android.view.View>(R.id.btnNuevoEvento).setOnClickListener {
            startActivity(Intent(this, CrearEventoActivity::class.java))
        }
    }

    // onResume se ejecuta cada vez que vuelvo a esta pantalla.
    // Así, si acabo de crear un evento, la lista ya sale actualizada.
    override fun onResume() {
        super.onResume()
        cargarEventos()
        Cabecera.actualizarNombre(this)
    }

    private fun cargarEventos() {

        val repository = EventoRepository(this)

        // Obtengo la fecha y hora actuales
        val ahora = java.time.LocalDateTime.now()

        // Filtro los eventos según la pestaña seleccionada
        val eventos = repository.listarEventos().filter { evento ->

            val fechaFin = java.time.LocalDateTime.parse(
                evento.fechaFin + "T" + evento.horaFin
            )

            val coincidePestana = if (pestañaSeleccionada == 0) {
                !fechaFin.isBefore(ahora)
            } else {
                fechaFin.isBefore(ahora)
            }

            val coincideBusqueda = evento.titulo.contains(textoBusqueda, ignoreCase = true)

            coincidePestana && coincideBusqueda
        }.toMutableList()

        // Muestro los eventos filtrados
        rvEventos.adapter = EventoAdapter(eventos) { id ->
            repository.eliminarEvento(id)
        }
    }
}