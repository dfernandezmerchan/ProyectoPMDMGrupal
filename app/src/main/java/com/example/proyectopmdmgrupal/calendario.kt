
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
import com.example.proyectopmdmgrupal.data.JsonManager

class calendario : AppCompatActivity() {

    private var fechaSeleccionada: LocalDate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val jsonManager = JsonManager(this)

        enableEdgeToEdge()
        setContentView(R.layout.activity_calendario)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val calendarView = findViewById<CalendarView>(R.id.calendarView)
        val tarjetaEvento = findViewById<androidx.cardview.widget.CardView>(R.id.tarjetaEvento)
        val textoMes = findViewById<TextView>(R.id.textoMes)
        val mesAnterior = findViewById<TextView>(R.id.mesAnterior)
        val mesSiguiente = findViewById<TextView>(R.id.mesSiguiente)

        val tituloEvento = findViewById<TextView>(R.id.tituloEvento)
        val descripcionEvento = findViewById<TextView>(R.id.descripcionEvento)
        val categoriaEvento = findViewById<TextView>(R.id.categoriaEvento)

        val mesActual = YearMonth.now()
        val diasSemana = daysOfWeek()

        val formatoMes = DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            Locale("es", "ES")
        )

        fun actualizarNombreMes(mes: YearMonth) {
            textoMes.text = mes.format(formatoMes)
                .replaceFirstChar { it.uppercase() }
        }

        calendarView.dayBinder = object : MonthDayBinder<DiaViewContainer> {

            override fun create(view: View) = DiaViewContainer(view) { dia ->
                if (dia.position == DayPosition.MonthDate) {

                    val fechaAnterior = fechaSeleccionada
                    fechaSeleccionada = dia.date

                    calendarView.notifyDateChanged(dia.date)

                    if (fechaAnterior != null) {
                        calendarView.notifyDateChanged(fechaAnterior)
                    }

                    // Mostrar la tarjeta del evento
                    // Convertimos la fecha seleccionada a texto
                    val fecha = dia.date.toString()

                    // Obtenemos los eventos de ese día
                    val eventos = jsonManager.obtenerEventosPorFecha(fecha)

                    Toast.makeText(this@calendario, "Eventos encontrados: ${eventos.size}", Toast.LENGTH_SHORT).show()
                    // Comprobamos si hay eventos
                    // Comprobamos si hay eventos
                    if (eventos.isNotEmpty()) {

                        // Cogemos el primer evento
                        val evento = eventos[0]

                        // Rellenamos los TextView
                        tituloEvento.text = evento.titulo
                        descripcionEvento.text = evento.descripcion
                        categoriaEvento.text = evento.categoria

                        // Mostramos la tarjeta
                        tarjetaEvento.visibility = View.VISIBLE

                    } else {

                        // Ocultamos la tarjeta si no hay eventos
                        tarjetaEvento.visibility = View.GONE

                    }
                }
            }

            override fun bind(container: DiaViewContainer, data: CalendarDay) {
                container.dia = data
                container.texto.text = data.date.dayOfMonth.toString()

                if (data.position == DayPosition.MonthDate) {
                    container.texto.visibility = View.VISIBLE

                    if (data.date == fechaSeleccionada) {
                        container.texto.setTextColor(Color.WHITE)

                        val fondo = GradientDrawable()
                        fondo.shape = GradientDrawable.OVAL
                        fondo.setColor(Color.BLUE)
                        container.texto.background = fondo

                    } else {
                        container.texto.setTextColor(Color.BLACK)
                        container.texto.background = null
                    }

                } else {
                    container.texto.visibility = View.INVISIBLE
                }
            }
        }

        calendarView.setup(
            mesActual.minusMonths(12),
            mesActual.plusMonths(12),
            diasSemana.first()
        )

        calendarView.scrollToMonth(mesActual)

        actualizarNombreMes(mesActual)

        // Actualizar el nombre cuando deslizamos el calendario
        calendarView.monthScrollListener = { mes ->
            actualizarNombreMes(mes.yearMonth)
        }

        // Flecha del mes anterior
        mesAnterior.setOnClickListener {
            calendarView.findFirstVisibleMonth()?.let { mes ->
                calendarView.smoothScrollToMonth(
                    mes.yearMonth.minusMonths(1)
                )
            }
        }

        // Flecha del mes siguiente
        mesSiguiente.setOnClickListener {
            calendarView.findFirstVisibleMonth()?.let { mes ->
                calendarView.smoothScrollToMonth(
                    mes.yearMonth.plusMonths(1)
                )
            }
        }
    }
}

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
