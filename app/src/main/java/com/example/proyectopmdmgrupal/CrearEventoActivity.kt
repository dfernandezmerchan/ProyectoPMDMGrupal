package com.example.proyectopmdmgrupal

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectopmdmgrupal.data.EventoRepository
import com.example.proyectopmdmgrupal.model.Evento
import java.util.Calendar
import java.util.Locale

// Pantalla con el formulario para crear un evento nuevo.
// Al guardar, el evento se valida y se guarda en el JSON con EventoRepository.
class CrearEventoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_evento)

        Cabecera.configurar(this, "Crear evento")

        val btnVolver = findViewById<ImageButton>(R.id.btnVolver)

        btnVolver.visibility = View.VISIBLE

        btnVolver.setOnClickListener {
            finish()
        }

        // Busco todos los campos del formulario
        val etTitulo = findViewById<EditText>(R.id.etTitulo)
        val etDescripcion = findViewById<EditText>(R.id.etDescripcion)
        val tvFechaInicio = findViewById<TextView>(R.id.tvFechaInicio)
        val tvFechaFin = findViewById<TextView>(R.id.tvFechaFin)
        val tvHoraInicio = findViewById<TextView>(R.id.tvHoraInicio)
        val tvHoraFin = findViewById<TextView>(R.id.tvHoraFin)
        val etLugar = findViewById<EditText>(R.id.etLugar)
        val etDireccion = findViewById<EditText>(R.id.etDireccion)
        val etCiudad = findViewById<EditText>(R.id.etCiudad)
        val spCategoria = findViewById<Spinner>(R.id.spCategoria)

        // Relleno el Spinner con las categorías
        val categorias = arrayOf("Académico", "Ciencias", "Deportivo", "Cultural", "Música", "Otros")
        spCategoria.adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categorias)

        // Compruebo si venimos a editar un evento
        val idEvento = intent.getIntExtra("idEvento", -1)

        val repository = EventoRepository(this)

        val eventoEditar = if (idEvento != -1) {
            repository.buscarEventoPorId(idEvento)
        } else {
            null
        }

        // Si existe el evento, relleno el formulario
        if (eventoEditar != null) {

            etTitulo.setText(eventoEditar.titulo)
            etDescripcion.setText(eventoEditar.descripcion)

            tvFechaInicio.text = eventoEditar.fechaInicio
            tvFechaFin.text = eventoEditar.fechaFin

            tvHoraInicio.text = eventoEditar.horaInicio
            tvHoraFin.text = eventoEditar.horaFin

            etLugar.setText(eventoEditar.nombreLugar)
            etDireccion.setText(eventoEditar.direccion)
            etCiudad.setText(eventoEditar.ciudad)

            val posicion = categorias.indexOf(eventoEditar.categoria)

            if (posicion != -1) {
                spCategoria.setSelection(posicion)
            }
        }


        // Al pulsar en las fechas abro un calendario
        tvFechaInicio.setOnClickListener { elegirFecha(tvFechaInicio) }
        tvFechaFin.setOnClickListener { elegirFecha(tvFechaFin) }

        // Al pulsar en las horas abro un reloj
        tvHoraInicio.setOnClickListener { elegirHora(tvHoraInicio) }
        tvHoraFin.setOnClickListener { elegirHora(tvHoraFin) }

        // Botón guardar
        findViewById<Button>(R.id.btnGuardar).setOnClickListener {

            // Compruebo que no haya campos vacíos
            if (etTitulo.text.isBlank() || etDescripcion.text.isBlank() ||
                tvFechaInicio.text.isBlank() || tvFechaFin.text.isBlank() ||
                tvHoraInicio.text.isBlank() || tvHoraFin.text.isBlank() ||
                etLugar.text.isBlank() || etCiudad.text.isBlank()) {

                Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Creo el evento con los datos. El id lo pongo a 0
            // porque el repositorio le pone uno nuevo al guardarlo.
            val evento = Evento(
                0,
                etTitulo.text.toString().trim(),
                etDescripcion.text.toString().trim(),
                tvFechaInicio.text.toString(),
                tvFechaFin.text.toString(),
                tvHoraInicio.text.toString(),
                tvHoraFin.text.toString(),
                etLugar.text.toString().trim(),
                etDireccion.text.toString().trim(),
                etCiudad.text.toString().trim(),
                spCategoria.selectedItem.toString()
            )

            // Compruebo si estamos editando o creando
            val guardado: Boolean

            if (eventoEditar != null) {

                // Mantengo el mismo ID del evento
                evento.id = eventoEditar.id

                // Actualizo el evento
                guardado = repository.actualizarEvento(evento)

            } else {

                // Creo un evento nuevo
                guardado = repository.crearEvento(evento)
            }

            // Compruebo si se ha guardado correctamente
            if (guardado) {

                if (eventoEditar != null) {
                    Toast.makeText(this, "Evento actualizado", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Evento creado", Toast.LENGTH_SHORT).show()
                }

                finish()

            } else {
                Toast.makeText(
                    this,
                    "No se ha podido guardar. Revisa los datos o si el evento ya existe",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Abre un calendario y escribe la fecha como año-mes-día (2026-12-20)
    private fun elegirFecha(campo: TextView) {
        val hoy = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, anio, mes, dia ->
                // El mes empieza en 0 (enero = 0), por eso le sumo 1
                campo.text = String.format(Locale.ROOT, "%04d-%02d-%02d", anio, mes + 1, dia)
            },
            hoy.get(Calendar.YEAR),
            hoy.get(Calendar.MONTH),
            hoy.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // Abre un reloj y escribe la hora como hora:minutos (09:30)
    private fun elegirHora(campo: TextView) {
        val ahora = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hora, minuto ->
                campo.text = String.format(Locale.ROOT, "%02d:%02d", hora, minuto)
            },
            ahora.get(Calendar.HOUR_OF_DAY),
            ahora.get(Calendar.MINUTE),
            true   // formato 24 horas
        ).show()
    }
}