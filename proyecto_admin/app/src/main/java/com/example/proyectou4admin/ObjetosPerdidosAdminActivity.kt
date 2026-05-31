package com.example.proyectou4admin

import android.app.AlertDialog
import android.view.LayoutInflater
import android.widget.EditText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.*

class ObjetosPerdidosAdminActivity : AppCompatActivity() {

    private lateinit var rvObjetos: RecyclerView
    private lateinit var fabAgregar: FloatingActionButton
    private lateinit var adapter: ObjetoPerdidoAdminAdapter
    private val objetosList = mutableListOf<ObjetoPerdido>()

    // Referencia al nodo de Firebase
    private val databaseReference = FirebaseDatabase.getInstance().getReference("objetos_perdidos")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_objetos_perdidos_admin)

        // Configurar Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbarAdmin)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        // Inicializar vistas
        rvObjetos = findViewById(R.id.rvObjetosAdmin)
        fabAgregar = findViewById(R.id.fabAgregarObjetoAdmin)

        // Configurar RecyclerView
        rvObjetos.layoutManager = LinearLayoutManager(this)
        adapter = ObjetoPerdidoAdminAdapter(objetosList) { objetoSeleccionado ->
            marcarComoEntregado(objetoSeleccionado)
        }
        rvObjetos.adapter = adapter

        // Cargar datos desde Firebase
        cargarObjetosPerdidos()

        // Botón para agregar
        fabAgregar.setOnClickListener {
            mostrarDialogoAgregarObjeto()
        }
    }

    private fun cargarObjetosPerdidos() {
        // Usamos addValueEventListener para que se actualice en tiempo real
        databaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                objetosList.clear()
                for (data in snapshot.children) {
                    val objeto = data.getValue(ObjetoPerdido::class.java)
                    if (objeto != null) {
                        objeto.id = data.key // Guardamos la llave de Firebase
                        objetosList.add(objeto)
                    }
                }
                // Invertimos la lista para ver los más recientes arriba
                objetosList.reverse()
                adapter.actualizarLista(objetosList)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ObjetosPerdidosAdminActivity, "Error al cargar datos", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun marcarComoEntregado(objeto: ObjetoPerdido) {
        // Actualizamos el campo 'estatus' a 'entregado' en Firebase
        objeto.id?.let { id ->
            databaseReference.child(id).child("estatus").setValue("entregado")
                .addOnSuccessListener {
                    Toast.makeText(this, "Objeto marcado como entregado", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun mostrarDialogoAgregarObjeto() {
        // Inflamos el diseño que acabamos de crear en XML
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_agregar_objeto, null)
        val etNombre = dialogView.findViewById<EditText>(R.id.etNombreObjeto)
        val etDescripcion = dialogView.findViewById<EditText>(R.id.etDescripcionObjeto)

        // Construimos la ventana emergente
        val builder = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton("Publicar") { dialog, _ ->
                val nombre = etNombre.text.toString().trim()
                val descripcion = etDescripcion.text.toString().trim()

                // Validamos que no envíen datos vacíos
                if (nombre.isNotEmpty() && descripcion.isNotEmpty()) {
                    guardarObjetoEnFirebase(nombre, descripcion)
                } else {
                    Toast.makeText(this, "Por favor, llena todos los campos", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss() // Cierra la ventana sin hacer nada
            }

        builder.create().show()
    }

    private fun guardarObjetoEnFirebase(nombre: String, descripcion: String) {
        // Obtenemos la fecha de hoy automáticamente
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fechaActual = sdf.format(Date())

        // Firebase .push() nos genera un ID único e irrepetible para el nuevo objeto
        val nuevoObjetoRef = databaseReference.push()
        val idObjeto = nuevoObjetoRef.key

        // Armamos el objeto con la estructura exacta de tu base de datos
        val nuevoObjeto = ObjetoPerdido(
            id = idObjeto,
            nombre_objeto = nombre,
            descripcion = descripcion,
            estatus = "perdido",    // Se asume perdido al reportarse
            fecha = fechaActual,
            id_publicador = "admin_central", // Etiqueta del administrador
            rol_publicador = "admin"
        )

        // Lo mandamos a la base de datos
        nuevoObjetoRef.setValue(nuevoObjeto)
            .addOnSuccessListener {
                Toast.makeText(this, "Objeto publicado en la comunidad", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error de conexión al publicar", Toast.LENGTH_SHORT).show()
            }
    }
}