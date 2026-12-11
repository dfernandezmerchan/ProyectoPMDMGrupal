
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
import com.example.proyectopmdmgrupal.model.Perfil

class PerfilActivity : AppCompatActivity() {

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

        val perfil = Perfil(
            nombre = preferencias.getString("nombre", "") ?: "",
            edad = preferencias.getString("edad", "") ?: "",
            correo = preferencias.getString("correo", "") ?: "",
            telefono = preferencias.getString("telefono", "") ?: "",
            edificio = preferencias.getString("edificio", "") ?: "",
            aula = preferencias.getString("aula", "") ?: "",
            estudios = preferencias.getString("estudios", "") ?: "",
            foto = preferencias.getString("foto", null)
        )

        // Mostrar los datos del perfil
        findViewById<TextView>(R.id.tvNombre).text = perfil.nombre

        findViewById<TextView>(R.id.tvEdad).text =
            if (perfil.edad.isNotEmpty()) "${perfil.edad} años" else ""

        findViewById<TextView>(R.id.tvCorreo).text = perfil.correo
        findViewById<TextView>(R.id.tvTelefono).text = perfil.telefono
        findViewById<TextView>(R.id.tvEdificio).text = perfil.edificio
        findViewById<TextView>(R.id.tvAula).text = perfil.aula
        findViewById<TextView>(R.id.tvEstudiando).text = perfil.estudios

        // Actualizar el saludo
        findViewById<TextView>(R.id.tvSaludoUsuario).text =
            if (perfil.nombre.isNotEmpty()) "¡Hola, ${perfil.nombre}!" else "¡Hola, usuario!"

        // Actualizar la cabecera
        Cabecera.configurar(
            this,
            if (perfil.nombre.isNotEmpty()) "Hola, ${perfil.nombre}" else "Mi perfil"
        )

        // Mostrar la foto guardada
        // Mostrar la foto guardada
        val imagen = findViewById<ImageView>(R.id.ivFotoPerfil)

        if (perfil.foto != null) {
            imagen.setImageURI(Uri.parse(perfil.foto))
        } else {
            imagen.setImageResource(android.R.drawable.ic_menu_myplaces)
        }
    }
}
