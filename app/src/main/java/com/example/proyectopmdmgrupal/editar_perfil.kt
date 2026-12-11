package com.example.proyectopmdmgrupal

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class editar_perfil : AppCompatActivity() {

    private var fotoSeleccionada: String? = null

    // Abrir el selector de imágenes del dispositivo
    private val seleccionarFoto =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->

            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (e: SecurityException) {
                    // Si no se puede conservar el permiso, mostramos igualmente la foto.
                }

                fotoSeleccionada = uri.toString()

                val imagen = findViewById<ImageView>(R.id.ivFotoPerfilEditar)
                imagen.setImageURI(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_perfil)

        // Configurar cabecera
        Cabecera.configurar(this, "Editar perfil")

        val btnVolver = findViewById<ImageButton>(R.id.btnVolver)
        btnVolver.visibility = View.VISIBLE
        btnVolver.setOnClickListener {
            finish()
        }

        // Obtener los campos
        val etNombre = findViewById<EditText>(R.id.etNombre)
        val etEdad = findViewById<EditText>(R.id.etEdad)
        val etCorreo = findViewById<EditText>(R.id.etCorreo)
        val etTelefono = findViewById<EditText>(R.id.etTelefono)
        val etEdificio = findViewById<EditText>(R.id.etEdificio)
        val etAula = findViewById<EditText>(R.id.etAula)
        val etEstudios = findViewById<EditText>(R.id.etEstudios)

        val imagen = findViewById<ImageView>(R.id.ivFotoPerfilEditar)

        // Recuperar los datos guardados
        val preferencias = getSharedPreferences("perfil", MODE_PRIVATE)

        etNombre.setText(preferencias.getString("nombre", ""))
        etEdad.setText(preferencias.getString("edad", ""))
        etCorreo.setText(preferencias.getString("correo", ""))
        etTelefono.setText(preferencias.getString("telefono", ""))
        etEdificio.setText(preferencias.getString("edificio", ""))
        etAula.setText(preferencias.getString("aula", ""))
        etEstudios.setText(preferencias.getString("estudios", ""))

        // Recuperar la foto
        fotoSeleccionada = preferencias.getString("foto", null)

        if (fotoSeleccionada != null) {
            imagen.setImageURI(Uri.parse(fotoSeleccionada))
        }

        // Botón para cambiar la foto
        val btnCambiarFoto = findViewById<MaterialButton>(R.id.btnCambiarFoto)

        btnCambiarFoto.setOnClickListener {
            seleccionarFoto.launch(arrayOf("image/*"))
        }

        // Guardar los cambios
        val btnGuardar = findViewById<MaterialButton>(R.id.btnGuardarPerfil)

        btnGuardar.setOnClickListener {

            preferencias.edit().apply {
                putString("nombre", etNombre.text.toString())
                putString("edad", etEdad.text.toString())
                putString("correo", etCorreo.text.toString())
                putString("telefono", etTelefono.text.toString())
                putString("edificio", etEdificio.text.toString())
                putString("aula", etAula.text.toString())
                putString("estudios", etEstudios.text.toString())
                putString("foto", fotoSeleccionada)
                apply()
            }

            Toast.makeText(
                this,
                "Perfil guardado correctamente",
                Toast.LENGTH_SHORT
            ).show()

            finish()
        }
    }
}
