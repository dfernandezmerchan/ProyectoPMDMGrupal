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

class calendario : AppCompatActivity() {

    // Guardo el día que está pulsado para pintarlo en azul
    private var fechaSeleccionada: LocalDate? = null

    private var fechasConEventos = setOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_calendario)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            // Ya he dejado el hueco aquí, así el menú de abajo no añade otro
            WindowInsetsCompat.CONSUMED
        }

        // Activo el menú de abajo con "Calendario" marcado
        MenuInferior.configurar(this, R.id.calendario)

        // Con esto leo los eventos guardados en el JSON
        val jsonManager = JsonManager(this)


        // Busco las vistas de la pantalla
        val calendarView = findViewById<CalendarView>(R.id.calendarView)
        val tarjetaEvento = findViewById<androidx.cardview.widget.CardView>(R.id.tarjetaEvento)
        val tvSinEventos = findViewById<TextView>(R.id.tvSinEventos)
        val textoMes = findViewById<TextView>(R.id.textoMes)
        val mesAnterior = findViewById<TextView>(R.id.mesAnterior)
        val mesSiguiente = findViewById<TextView>(R.id.mesSiguiente)
        val tituloEvento = findViewById<TextView>(R.id.tituloEvento)
        val descripcionEvento = findViewById<TextView>(R.id.descripcionEvento)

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

                    // Leo todos los eventos y me quedo con los que empiezan ese día
                    val eventos = jsonManager.leerEventos().filter { it.fechaInicio == fecha }

                    if (eventos.isNotEmpty()) {
                        // Hay eventos: relleno la tarjeta con el primero y la enseño
                        val evento = eventos[0]
                        tituloEvento.text = evento.titulo
                        descripcionEvento.text = evento.descripcion

                        tarjetaEvento.visibility = View.VISIBLE
                        tvSinEventos.visibility = View.GONE
                    } else {
                        // No hay eventos: oculto la tarjeta y enseño el mensaje
                        tarjetaEvento.visibility = View.GONE
                        tvSinEventos.visibility = View.VISIBLE
                    }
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

    override fun onResume() {
        super.onResume()

        val jsonManager = JsonManager(this)

        fechasConEventos = jsonManager.leerEventos().map {
            it.fechaInicio
        }.toSet()

        findViewById<CalendarView>(R.id.calendarView).notifyCalendarChanged()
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