package com.example.proyectou4admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import android.content.Intent

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Vincular las tarjetas del menú desde el XML
        val cardComputo = findViewById<CardView>(R.id.cardAdminComputo)
        val cardBiblioteca = findViewById<CardView>(R.id.cardAdminBiblioteca)
        val cardAvisos = findViewById<CardView>(R.id.cardAdminAvisos)
        val cardQuejas = findViewById<CardView>(R.id.cardAdminQuejas)
        val cardObjetos = findViewById<CardView>(R.id.cardAdminObjetos)


        // Asignar los eventos de escucha para cada funcionalidad
        cardComputo.setOnClickListener {
            val intent = Intent(this@MainActivity, ComputoAdminActivity::class.java)
            startActivity(intent)
        }

        // MODIFICADO: Ahora abre la pantalla de BibliotecaAdminActivity con éxito
        cardBiblioteca.setOnClickListener {
            Toast.makeText(this, "Abriendo: Monitor de Biblioteca", Toast.LENGTH_SHORT).show()
            val intent = Intent(this@MainActivity, BibliotecaAdminActivity::class.java)
            startActivity(intent)
        }

        cardAvisos.setOnClickListener {
            val intent = Intent(this, PublicarAvisosActivity::class.java)
            startActivity(intent)
        }

        cardQuejas.setOnClickListener {
            val intent = Intent(this, QuejasAdminActivity::class.java)
            startActivity(intent)
            // Aquí agregaremos el Intent hacia QuejasAdminActivity en el futuro
        }

        cardObjetos.setOnClickListener {
            val intent = Intent(this, ObjetosPerdidosAdminActivity::class.java)
            startActivity(intent)
            // Aquí agregaremos el Intent hacia ObjetosAdminActivity en el futuro
        }
    }
}