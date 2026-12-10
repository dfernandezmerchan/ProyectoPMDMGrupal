package com.example.proyectopmdmgrupal.model

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import com.example.proyectopmdmgrupal.MainActivity
import com.example.proyectopmdmgrupal.R
import com.example.proyectopmdmgrupal.calendario
import com.google.android.material.bottomnavigation.BottomNavigationView

// Objeto para configurar el menú de abajo en cualquier pantalla.
// Solo hay que llamar a MenuInferior.configurar(this, R.id.xxx) después del setContentView,
// pasando el botón que tiene que salir marcado en esa pantalla.
object MenuInferior {

    fun configurar(activity: Activity, seleccionado: Int) {
        val bottomNav = activity.findViewById<BottomNavigationView>(R.id.bottomNav)

        // Marco el botón de la pantalla en la que estoy
        bottomNav.selectedItemId = seleccionado

        bottomNav.setOnItemSelectedListener { item ->
            // Si pulso el botón de la pantalla en la que ya estoy, no hago nada
            if (item.itemId == seleccionado) return@setOnItemSelectedListener true

            // Elijo a qué pantalla va cada botón
            val destino = when (item.itemId) {
                R.id.inicio -> MainActivity::class.java
                R.id.calendario -> calendario::class.java
                else -> null
            }

            if (destino == null) {
                // Las pantallas que todavía no existen
                Toast.makeText(activity, "Próximamente", Toast.LENGTH_SHORT).show()
            } else {
                // Abro la pantalla. Con REORDER_TO_FRONT, si ya estaba abierta
                // la traigo delante en vez de crear otra nueva encima.
                val intent = Intent(activity, destino)
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                activity.startActivity(intent)
            }

            // Devuelvo false para que aquí no cambie el botón marcado:
            // la pantalla nueva ya marca el suyo.
            false
        }
    }
}