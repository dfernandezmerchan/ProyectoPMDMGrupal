
package com.example.proyectopmdmgrupal

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class Perfil : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        // Configurar la cabecera
        Cabecera.configurar(this, "Mi perfil")

        // Botón para volver
        val btnVolver = findViewById<ImageButton>(R.id.btnVolver)
        btnVolver.visibility = View.VISIBLE
        btnVolver.setOnClickListener {
            finish()
        }

        // Botón para editar el perfil
        val btnEditar = findViewById<MaterialButton>(R.id.btnEditarPerfil)
        btnEditar.setOnClickListener {
            val intent = Intent(this, editar_perfil::class.java)
            startActivity(intent)
        }
    }

    // Actualizar los datos del perfil
    override fun onResume() {
        super.onResume()

        val preferencias = getSharedPreferences("perfil", MODE_PRIVATE)

        val nombre = preferencias.getString("nombre", "") ?: ""
        val edad = preferencias.getString("edad", "") ?: ""
        val correo = preferencias.getString("correo", "") ?: ""
        val telefono = preferencias.getString("telefono", "") ?: ""
        val edificio = preferencias.getString("edificio", "") ?: ""
        val aula = preferencias.getString("aula", "") ?: ""
        val estudios = preferencias.getString("estudios", "") ?: ""
        val foto = preferencias.getString("foto", null)

        // Mostrar los datos
        findViewById<TextView>(R.id.tvNombre).text = nombre
        findViewById<TextView>(R.id.tvEdad).text =
            if (edad.isNotEmpty()) "$edad años" else ""

        findViewById<TextView>(R.id.tvCorreo).text = correo
        findViewById<TextView>(R.id.tvTelefono).text = telefono
        findViewById<TextView>(R.id.tvEdificio).text = edificio
        findViewById<TextView>(R.id.tvAula).text = aula
        findViewById<TextView>(R.id.tvEstudiando).text = estudios

        // Actualizar el saludo
        findViewById<TextView>(R.id.tvSaludoUsuario).text =
            if (nombre.isNotEmpty()) "¡Hola, $nombre!" else "¡Hola, usuario!"

        // Actualizar la cabecera
        Cabecera.configurar(
            this,
            if (nombre.isNotEmpty()) "Hola, $nombre" else "Mi perfil"
        )

        // Mostrar la foto guardada
        val imagen = findViewById<ImageView>(R.id.ivFotoPerfil)

        if (foto != null) {
            try {
                imagen.setImageURI(Uri.parse(foto))
            } catch (e: Exception) {
                imagen.setImageResource(android.R.drawable.ic_menu_myplaces)
            }
        }
    }
}
