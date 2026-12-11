package com.example.proyectopmdmgrupal

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.proyectopmdmgrupal.data.EventoRepository
import com.example.proyectopmdmgrupal.model.Evento
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class Notificaciones : AppCompatActivity() {

    private lateinit var contenedor: LinearLayout
    private val prefsName = "notificaciones_repo_prefs"
    private val keyEliminadas = "ids_notificaciones_eliminadas"
    private val keyProgramadas = "firmas_alarmas_programadas"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notificaciones)

        // Cabecera idéntica a MainActivity
        Cabecera.configurar(this, "Hola! USER")

        // Menú inferior con la pestaña "Alertas" marcada
        MenuInferior.configurar(this, R.id.alertas)

        val btnVolver = findViewById<ImageButton>(R.id.btnVolver)
        contenedor = findViewById(R.id.contenedorNotificaciones)

        btnVolver.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        sincronizarNotificacionesConRepositorio()
    }

    private fun sincronizarNotificacionesConRepositorio() {
        contenedor.removeAllViews()

        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val eliminadas = prefs.getStringSet(keyEliminadas, emptySet())?.toMutableSet() ?: mutableSetOf()
        val programadas = prefs.getStringSet(keyProgramadas, emptySet())?.toMutableSet() ?: mutableSetOf()

        // Conectamos directamente con EventoRepository (la fuente oficial de la app)
        val repository = EventoRepository(this)
        val listaEventos = repository.listarEventos()

        // Limpiamos de "eliminadas" los IDs de eventos que ya fueron borrados en MainActivity
        val idsExistentes = listaEventos.map { it.id.toString() }.toSet()
        if (eliminadas.retainAll(idsExistentes)) {
            prefs.edit().putStringSet(keyEliminadas, eliminadas).apply()
        }

        // Recorremos en orden inverso para mostrar arriba los eventos recién creados en CrearEventoActivity
        for (evento in listaEventos.asReversed()) {
            val idStr = evento.id.toString()

            // Firma única: si el usuario edita la fecha/hora del evento, cambia la firma y reprograma la alarma
            val firmaAlarma = "${evento.id}_${evento.fechaInicio}_${evento.horaInicio}"
            if (!programadas.contains(firmaAlarma)) {
                programarAlarmaDosDiasAntes(evento)
                programadas.add(firmaAlarma)
                prefs.edit().putStringSet(keyProgramadas, programadas).apply()
            }

            // Si el usuario pulsó la X en esta tarjeta, no la dibujamos
            if (eliminadas.contains(idStr)) continue

            contenedor.addView(crearCardNotificacion(evento, eliminadas))
        }
    }

    private fun crearCardNotificacion(
        evento: Evento,
        eliminadas: MutableSet<String>
    ): CardView {
        val density = resources.displayMetrics.density
        val dp16 = (16 * density).toInt()
        val dp12 = (12 * density).toInt()
        val dp4 = (4 * density).toInt()

        val cardView = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, dp12)
            }
            radius = 12 * density
            cardElevation = 4 * density
            setCardBackgroundColor(Color.WHITE)
        }

        val fila = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp16, dp16, dp16, dp16)
        }

        val columnaTextos = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val iconoCategoria = obtenerEmojiCategoria(evento.categoria)

        val tvAviso = TextView(this).apply {
            text = "⏰ Aviso automático (2 días antes) • ${evento.categoria}"
            textSize = 12f
            setTextColor(Color.parseColor("#E65100"))
            setTypeface(null, Typeface.BOLD)
        }

        val tvTitulo = TextView(this).apply {
            text = "$iconoCategoria ${evento.titulo}"
            textSize = 16f
            setTextColor(Color.BLACK)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp4, 0, dp4)
        }

        val fechaBonita = formatearFechaLegible(evento.fechaInicio)
        val tvCuando = TextView(this).apply {
            text = "Ocurrirá el $fechaBonita (${evento.horaInicio} - ${evento.horaFin})\n📍 ${evento.nombreLugar}, ${evento.ciudad}"
            textSize = 13f
            setTextColor(Color.DKGRAY)
        }

        columnaTextos.addView(tvAviso)
        columnaTextos.addView(tvTitulo)
        columnaTextos.addView(tvCuando)

        // Botón X para eliminar la notificación de la vista de forma persistente
        val btnEliminar = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
            setBackgroundColor(Color.TRANSPARENT)
            contentDescription = "Eliminar notificación"
            setOnClickListener {
                eliminadas.add(evento.id.toString())
                getSharedPreferences(prefsName, Context.MODE_PRIVATE)
                    .edit()
                    .putStringSet(keyEliminadas, eliminadas)
                    .apply()

                contenedor.removeView(cardView)
            }
        }

        fila.addView(columnaTextos)
        fila.addView(btnEliminar)
        cardView.addView(fila)

        return cardView
    }

    private fun programarAlarmaDosDiasAntes(evento: Evento) {
        val timestampAviso = calcularTimestampDosDiasAntes(evento.fechaInicio, evento.horaInicio) ?: return

        // Si el momento de "2 días antes" aún no ha llegado, programamos para esa fecha exacta.
        // Si ya estamos dentro de los 2 días previos (y el evento aún no ha empezado), avisamos en 5 segundos.
        val timestampEvento = calcularTimestampEvento(evento.fechaInicio, evento.horaInicio) ?: return
        val ahora = System.currentTimeMillis()

        val tiempoDisparo = when {
            timestampAviso > ahora -> timestampAviso
            timestampEvento > ahora -> ahora + 5_000L
            else -> return // El evento ya ocurrió en el pasado
        }

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, NotificacionReceiver::class.java).apply {
            putExtra("ID_EVENTO", evento.id)
            putExtra("TITULO", evento.titulo)
            putExtra("FECHA", formatearFechaLegible(evento.fechaInicio))
            putExtra("HORARIO", "${evento.horaInicio} - ${evento.horaFin}")
            putExtra("LUGAR", evento.nombreLugar)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            evento.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.set(AlarmManager.RTC_WAKEUP, tiempoDisparo, pendingIntent)
    }

    /**
     * Usa el mismo formato ISO ("yyyy-MM-dd" + "T" + "HH:mm") que MainActivity y CrearEventoActivity
     * y resta exactamente 2 días.
     */
    private fun calcularTimestampDosDiasAntes(fechaStr: String, horaStr: String): Long? {
        return try {
            val fechaHoraEvento = LocalDateTime.parse("${fechaStr.trim()}T${horaStr.trim()}")
            val fechaHoraAviso = fechaHoraEvento.minusDays(2)
            fechaHoraAviso.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } catch (_: Exception) {
            null
        }
    }

    private fun calcularTimestampEvento(fechaStr: String, horaStr: String): Long? {
        return try {
            val fechaHoraEvento = LocalDateTime.parse("${fechaStr.trim()}T${horaStr.trim()}")
            fechaHoraEvento.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } catch (_: Exception) {
            null
        }
    }

    private fun formatearFechaLegible(fechaIso: String): String {
        return try {
            val date = java.time.LocalDate.parse(fechaIso.trim())
            date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        } catch (_: Exception) {
            fechaIso
        }
    }

    private fun obtenerEmojiCategoria(categoria: String): String {
        return when (categoria) {
            "Académico" -> "🎓"
            "Ciencias" -> "🔬"
            "Deportivo" -> "⚽"
            "Cultural" -> "🎭"
            "Música" -> "🎵"
            else -> "📅"
        }
    }
}