package com.example.proyectou4admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class QuejasAdminActivity : AppCompatActivity() {

    private lateinit var rvQuejas: RecyclerView
    private lateinit var adapter: QuejaAdminAdapter
    private val quejasList = mutableListOf<Queja>()
    private val databaseReference = FirebaseDatabase.getInstance().getReference("quejas")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quejas_admin)

        val toolbar = findViewById<Toolbar>(R.id.toolbarQuejasAdmin)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        rvQuejas = findViewById(R.id.rvQuejasAdmin)
        rvQuejas.layoutManager = LinearLayoutManager(this)

        adapter = QuejaAdminAdapter(quejasList) { queja ->
            marcarComoAtendida(queja)
        }
        rvQuejas.adapter = adapter

        cargarQuejas()
    }

    private fun cargarQuejas() {
        databaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                quejasList.clear()
                for (data in snapshot.children) {
                    val queja = data.getValue(Queja::class.java)
                    if (queja != null) {
                        queja.id = data.key
                        quejasList.add(queja)
                    }
                }
                quejasList.reverse() // Para ver las más nuevas hasta arriba
                adapter.actualizarLista(quejasList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@QuejasAdminActivity, "Error al cargar quejas", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun marcarComoAtendida(queja: Queja) {
        queja.id?.let { id ->
            databaseReference.child(id).child("estatus").setValue("atendida")
                .addOnSuccessListener {
                    Toast.makeText(this, "Queja marcada como atendida", Toast.LENGTH_SHORT).show()
                }
        }
    }
}