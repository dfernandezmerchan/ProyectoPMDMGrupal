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


        //Botones cabecera
        Cabecera.configurar(this, "Hola! USER")
        MenuInferior.configurar(this, R.id.inicio)


    }
}