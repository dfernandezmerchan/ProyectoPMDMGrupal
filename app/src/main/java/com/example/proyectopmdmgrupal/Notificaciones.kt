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
import com.example.proyectopmdmgrupal.data.JsonManager
import com.example.proyectopmdmgrupal.model.Evento
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class Notificaciones : AppCompatActivity() {

    private lateinit var contenedor: LinearLayout
    private val prefsName = "notificaciones_json_prefs"
    private val keyEliminadas = "ids_notificaciones_eliminadas"
    private val keyProgramadas = "ids_notificaciones_programadas"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notificaciones)

        val btnVolver = findViewById<ImageButton>(R.id.btnVolver)
        contenedor = findViewById(R.id.contenedorNotificaciones)

        btnVolver.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        cargarNotificacionesDesdeJson()
    }


    //LECTURA JSON y sincronizacion con archivo
    private fun cargarNotificacionesDesdeJson() {
        contenedor.removeAllViews()

        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val eliminadas = prefs.getStringSet(keyEliminadas, emptySet())?.toMutableSet() ?: mutableSetOf()
        val programadas = prefs.getStringSet(keyProgramadas, emptySet())?.toMutableSet() ?: mutableSetOf()

        // Leemos directamente los eventos reales guardados en eventos.json
        val listaEventos = try {
            JsonManager(this).leerEventos()
        } catch (e: Exception) {
            emptyList()
        }

        // Recorremos en orden inverso para que los eventos recién creados salgan arriba
        for (evento in listaEventos.asReversed()) {
            val idStr = evento.id.toString()

            // Si el usuario pulsó la X en este evento, lo saltamos
            if (eliminadas.contains(idStr)) continue

            // Si es un evento nuevo en el JSON cuya alarma a 2 días no estaba programada, la programamos
            if (!programadas.contains(idStr)) {
                programarAlarmaDosDiasAntes(evento)
                programadas.add(idStr)
                prefs.edit().putStringSet(keyProgramadas, programadas).apply()
            }

            contenedor.addView(crearCardNotificacion(evento, eliminadas))
        }
    }


    //CREACION TARJETA, como se creara cada una y con que vista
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

        val tvAviso = TextView(this).apply {
            text = "⏰ Recordatorio (2 días antes) • ${evento.categoria}"
            textSize = 12f
            setTextColor(Color.parseColor("#E65100"))
            setTypeface(null, Typeface.BOLD)
        }

        val tvTitulo = TextView(this).apply {
            text = evento.titulo
            textSize = 16f
            setTextColor(Color.BLACK)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp4, 0, dp4)
        }

        val tvCuando = TextView(this).apply {
            text = "Ocurrirá el ${evento.fechaInicio} (${evento.horaInicio} - ${evento.horaFin})\n📍 ${evento.nombreLugar}, ${evento.ciudad}"
            textSize = 13f
            setTextColor(Color.DKGRAY)
        }

        columnaTextos.addView(tvAviso)
        columnaTextos.addView(tvTitulo)
        columnaTextos.addView(tvCuando)

        // Botón X para descartar la notificación y que no vuelva a salir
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



    //ALARMA calculada para enviar notificacion a los 2 dias
    private fun programarAlarmaDosDiasAntes(evento: Evento) {
        val timestampAviso = calcularTimestampDosDiasAntes(evento.fechaInicio, evento.horaInicio) ?: return
        if (timestampAviso <= System.currentTimeMillis()) return

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, NotificacionReceiver::class.java).apply {
            putExtra("ID_EVENTO", evento.id)
            putExtra("TITULO", evento.titulo)
            putExtra("FECHA", evento.fechaInicio)
            putExtra("HORARIO", "${evento.horaInicio} - ${evento.horaFin}")
            putExtra("LUGAR", evento.nombreLugar)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            evento.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.set(AlarmManager.RTC_WAKEUP, timestampAviso, pendingIntent)
    }
    //METODO comprobar notificacion 2 dias antes
    private fun calcularTimestampDosDiasAntes(fechaStr: String, horaStr: String): Long? {
        val formatosPosibles = listOf("dd/MM/yyyy HH:mm", "yyyy-MM-dd HH:mm", "dd-MM-yyyy HH:mm")
        val textoCompleto = "${fechaStr.trim()} ${horaStr.trim()}"

        for (formato in formatosPosibles) {
            try {
                val sdf = SimpleDateFormat(formato, Locale.getDefault()).apply {
                    isLenient = false
                }
                val date = sdf.parse(textoCompleto) ?: continue
                return Calendar.getInstance().apply {
                    time = date
                    add(Calendar.DAY_OF_YEAR, -2) //ammount de dias menos desde evento para mandar notificacion
                }.timeInMillis
            } catch (_: Exception) {
            }
        }
        return null
    }
}