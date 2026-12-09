package com.example.proyectopmdmgrupal

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class Perfil : AppCompatActivity() {



    //Iniciando PERMISOS
    private val gestorPermisos = Permisos(this)



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)




        //PERMISOS llamada metodo
        gestorPermisos.verificarYSolicitar()




        val btnSignOut = findViewById<MaterialButton>(R.id.btnSignOut)

        // Acción del botón SIGN OUT
        btnSignOut.setOnClickListener {
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}