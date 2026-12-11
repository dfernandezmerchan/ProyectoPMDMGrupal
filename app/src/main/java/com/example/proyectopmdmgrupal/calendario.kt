package com.example.proyectopmdmgrupal

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.proyectopmdmgrupal.data.JsonManager
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.view.CalendarView
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectopmdmgrupal.data.EventoRepository

class calendario : AppCompatActivity() {

    // Guardo el día que está pulsado para pintarlo en azul
    private var fechaSeleccionada: LocalDate? = null

    private var fechasConEventos = setOf<String>()

    private lateinit var recyclerEventos: RecyclerView
    private lateinit var tvSinEventos: TextView
    private lateinit var repository: EventoRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_calendario)

        // Configuro la cabecera
        Cabecera.configurar(this, "Calendario")

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, 0)
            insets
        }

        // Activo el menú de abajo con "Calendario" marcado
        MenuInferior.configurar(this, R.id.calendario)

        repository = EventoRepository(this)

        recyclerEventos = findViewById(R.id.rvEventosCalendario)
        tvSinEventos = findViewById(R.id.tvSinEventos)

        // Los eventos se colocarán uno debajo de otro
        recyclerEventos.layoutManager = LinearLayoutManager(this)

        // Con esto leo los eventos guardados en el JSON
        val jsonManager = JsonManager(this)


        // Busco las vistas de la pantalla
        val calendarView = findViewById<CalendarView>(R.id.calendarView)
        val textoMes = findViewById<TextView>(R.id.textoMes)
        val mesAnterior = findViewById<TextView>(R.id.mesAnterior)
        val mesSiguiente = findViewById<TextView>(R.id.mesSiguiente)

        val mesActual = YearMonth.now()
        val diasSemana = daysOfWeek()

        val formatoMes = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("es", "ES"))

        // Pone el nombre del mes arriba con la primera letra en mayúscula
        fun actualizarNombreMes(mes: YearMonth) {
            textoMes.text = mes.format(formatoMes).replaceFirstChar { it.uppercase() }
        }

        calendarView.dayBinder = object : MonthDayBinder<DiaViewContainer> {

            // Lo que pasa al pulsar un día
            override fun create(view: View) = DiaViewContainer(view) { dia ->
                if (dia.position == DayPosition.MonthDate) {

                    // Cambio el día seleccionado y repinto el nuevo y el anterior
                    val fechaAnterior = fechaSeleccionada
                    fechaSeleccionada = dia.date
                    calendarView.notifyDateChanged(dia.date)
                    if (fechaAnterior != null) {
                        calendarView.notifyDateChanged(fechaAnterior)
                    }

                    // Paso la fecha a texto (2026-12-20), que es como está en el JSON
                    val fecha = dia.date.toString()

                    mostrarEventosDelDia(dia.date)

                }
            }

            // Cómo se dibuja cada día
            override fun bind(container: DiaViewContainer, data: CalendarDay) {
                container.dia = data
                container.texto.text = data.date.dayOfMonth.toString()

                if (data.position == DayPosition.MonthDate) {
                    container.texto.visibility = View.VISIBLE

                    // Compruebo qué color debe tener el día
                    val colorFondo = when {
                        data.date == fechaSeleccionada -> Color.BLUE
                        data.date == LocalDate.now() -> Color.rgb(114, 84, 232)
                        fechasConEventos.contains(data.date.toString()) -> Color.rgb(190, 235, 205)
                        else -> null
                    }

                    if (colorFondo != null) {
                        val fondo = GradientDrawable()
                        fondo.shape = GradientDrawable.OVAL
                        fondo.setColor(colorFondo)

                        container.texto.background = fondo

                        // Texto blanco para los días seleccionados y el día actual
                        if (data.date == fechaSeleccionada || data.date == LocalDate.now()) {
                            container.texto.setTextColor(Color.WHITE)
                        } else {
                            container.texto.setTextColor(Color.rgb(30, 100, 50))
                        }

                    } else {
                        container.texto.setTextColor(Color.BLACK)
                        container.texto.background = null
                    }
                } else {
                    // Los días de otros meses no se ven
                    container.texto.visibility = View.INVISIBLE
                }
            }
        }

        // El calendario va de 12 meses antes a 12 meses después
        calendarView.setup(mesActual.minusMonths(12), mesActual.plusMonths(12), diasSemana.first())
        calendarView.scrollToMonth(mesActual)
        actualizarNombreMes(mesActual)

        // Cambio el nombre del mes al deslizar
        calendarView.monthScrollListener = { mes ->
            actualizarNombreMes(mes.yearMonth)
        }

        // Flecha del mes anterior
        mesAnterior.setOnClickListener {
            calendarView.findFirstVisibleMonth()?.let { mes ->
                calendarView.smoothScrollToMonth(mes.yearMonth.minusMonths(1))
            }
        }

        // Flecha del mes siguiente
        mesSiguiente.setOnClickListener {
            calendarView.findFirstVisibleMonth()?.let { mes ->
                calendarView.smoothScrollToMonth(mes.yearMonth.plusMonths(1))
            }
        }
    }

    // Cargo todos los eventos que empiezan en el día seleccionado
    private fun mostrarEventosDelDia(fecha: LocalDate) {

        val eventos = repository.listarEventos().filter {
            it.fechaInicio == fecha.toString()
        }

        if (eventos.isNotEmpty()) {

            // Muestro las tarjetas reutilizando el adaptador de Home
            recyclerEventos.adapter = EventoAdapter(eventos.toMutableList()) { id ->

                // Si se elimina un evento, también actualizo el JSON
                repository.eliminarEvento(id)

                // Actualizo los días que tienen eventos
                fechasConEventos = repository.listarEventos().map {
                    it.fechaInicio
                }.toSet()

                findViewById<CalendarView>(R.id.calendarView).notifyCalendarChanged()
            }

            recyclerEventos.visibility = View.VISIBLE
            tvSinEventos.visibility = View.GONE

        } else {

            recyclerEventos.adapter = null
            recyclerEventos.visibility = View.GONE
            tvSinEventos.visibility = View.VISIBLE
        }
    }


    override fun onResume() {
        super.onResume()

        // Actualizo las fechas que tienen eventos
        fechasConEventos = repository.listarEventos().map {
            it.fechaInicio
        }.toSet()

        findViewById<CalendarView>(R.id.calendarView).notifyCalendarChanged()

        // Si ya había un día seleccionado, vuelvo a cargar sus eventos
        if (fechaSeleccionada != null) {
            mostrarEventosDelDia(fechaSeleccionada!!)
        }
    }

}

// Cada casilla de día del calendario
class DiaViewContainer(
    view: View,
    private val alPulsar: (CalendarDay) -> Unit
) : ViewContainer(view) {

    val texto = view.findViewById<TextView>(R.id.calendarDayText)

    lateinit var dia: CalendarDay

    init {
        view.setOnClickListener {
            alPulsar(dia)
        }
    }
}