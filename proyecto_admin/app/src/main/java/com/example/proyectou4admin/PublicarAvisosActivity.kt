package com.example.proyectou4admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class PublicarAvisosActivity : AppCompatActivity() {

    private lateinit var databaseRef: DatabaseReference
    private val listaAvisos = ArrayList<Aviso>()
    private lateinit var adapter: AvisosAdapter

    private var isEditing = false
    private var avisoIdSeleccionado = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_publicar_avisos)

        // Conexión exclusiva a Realtime Database (Texto puro, libre de planes)
        databaseRef = FirebaseDatabase.getInstance().getReference("avisos")

        val tvFormStatus = findViewById<TextView>(R.id.tvFormStatus)
        val etTitulo = findViewById<EditText>(R.id.etAvisoTitulo)
        val etContenido = findViewById<EditText>(R.id.etAvisoContenido)
        val etImagen = findViewById<EditText>(R.id.etAvisoImagen)
        val etLink = findViewById<EditText>(R.id.etAvisoLink)
        val btnGuardar = findViewById<Button>(R.id.btnGuardarAviso)
        val btnCancelar = findViewById<Button>(R.id.btnCancelarEdicion)

        val rvAvisos = findViewById<RecyclerView>(R.id.rvAvisosAdmin)
        rvAvisos.layoutManager = LinearLayoutManager(this)

        adapter = AvisosAdapter(listaAvisos,
            onEditClick = { aviso ->
                isEditing = true
                avisoIdSeleccionado = aviso.id
                etTitulo.setText(aviso.titulo)
                etContenido.setText(aviso.contenido)
                etImagen.setText(aviso.imagen_url)
                etLink.setText(aviso.link_externo)

                tvFormStatus.text = "Modificando Anuncio Seleccionado"
                btnGuardar.text = "ACTUALIZAR"
                btnCancelar.visibility = View.VISIBLE
            },
            onDeleteClick = { aviso ->
                databaseRef.child(aviso.id).removeValue().addOnSuccessListener {
                    Toast.makeText(this, "Anuncio eliminado correctamente", Toast.LENGTH_SHORT).show()
                }
            }
        )
        rvAvisos.adapter = adapter

        // Escuchar inserciones y cambios en tiempo real
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaAvisos.clear()
                for (data in snapshot.children) {
                    val aviso = data.getValue(Aviso::class.java)
                    if (aviso != null) {
                        listaAvisos.add(aviso)
                    }
                }
                listaAvisos.reverse() // El más reciente al inicio
                adapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        btnGuardar.setOnClickListener {
            val titulo = etTitulo.text.toString().trim()
            val contenido = etContenido.text.toString().trim()
            val imagen = etImagen.text.toString().trim()
            val link = etLink.text.toString().trim()

            if (titulo.isEmpty() || contenido.isEmpty()) {
                Toast.makeText(this, "Título y Contenido obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Identificar si guardamos uno nuevo o machacamos el ID existente al editar
            val idFinal = if (isEditing) avisoIdSeleccionado else databaseRef.push().key ?: return@setOnClickListener
            val aviso = Aviso(idFinal, titulo, contenido, imagen, link, obtenerFechaActual())

            databaseRef.child(idFinal).setValue(aviso).addOnSuccessListener {
                Toast.makeText(this, if (isEditing) "Actualizado con éxito" else "Publicado en el muro", Toast.LENGTH_SHORT).show()
                limpiarFormulario(etTitulo, etContenido, etImagen, etLink, tvFormStatus, btnGuardar, btnCancelar)
            }.addOnFailureListener {
                Toast.makeText(this, "Error al guardar en la nube", Toast.LENGTH_SHORT).show()
            }
        }

        btnCancelar.setOnClickListener {
            limpiarFormulario(etTitulo, etContenido, etImagen, etLink, tvFormStatus, btnGuardar, btnCancelar)
        }
    }

    private fun obtenerFechaActual(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun limpiarFormulario(etT: EditText, etC: EditText, etI: EditText, etL: EditText, tvStatus: TextView, btnG: Button, btnCan: Button) {
        etT.text.clear()
        etC.text.clear()
        etI.text.clear()
        etL.text.clear()
        isEditing = false
        avisoIdSeleccionado = ""
        tvStatus.text = "Crear Nuevo Anuncio"
        btnG.text = "PUBLICAR"
        btnCan.visibility = View.GONE
    }

    // Adaptador interno con la herencia de ViewHolder corregida
    private class AvisosAdapter(
        private val avisos: List<Aviso>,
        private val onEditClick: (Aviso) -> Unit,
        private val onDeleteClick: (Aviso) -> Unit
    ) : RecyclerView.Adapter<AvisosAdapter.ViewHolder>() {

        // CORREGIDO: Ahora hereda correctamente de RecyclerView.ViewHolder
        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvTitulo: TextView = view.findViewById(R.id.tvItemTitle)
            val tvFecha: TextView = view.findViewById(R.id.tvItemFecha)
            val tvContenido: TextView = view.findViewById(R.id.tvItemContenido)
            val btnEditar: Button = view.findViewById(R.id.btnItemEditar)
            val btnEliminar: Button = view.findViewById(R.id.btnItemEliminar)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_aviso_admin, parent, false)
            return ViewHolder(v)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val aviso = avisos[position]
            holder.tvTitulo.text = aviso.titulo
            holder.tvFecha.text = aviso.fecha
            holder.tvContenido.text = aviso.contenido
            holder.btnEditar.setOnClickListener { onEditClick(aviso) }
            holder.btnEliminar.setOnClickListener { onDeleteClick(aviso) }
        }

        override fun getItemCount() = avisos.size
    }
}