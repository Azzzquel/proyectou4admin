package com.example.proyectou4admin

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.database.*

class ComputoAdminActivity : AppCompatActivity() {

    private lateinit var databaseRef: DatabaseReference
    private var firebaseListener: ValueEventListener? = null

    private lateinit var gridLayout: GridLayout
    private lateinit var spinnerHorarios: Spinner

    private var horaActualSeleccionada = "07:00-08:00"
    private val listaComputadoras = mutableMapOf<String, Computadora>()
    private val iconosViews = mutableMapOf<String, ImageView>()

    private val bloquesHorarios = arrayOf(
        "07:00-08:00", "08:00-09:00", "09:00-10:00", "10:00-11:00",
        "11:00-12:00", "12:00-13:00", "13:00-14:00", "14:00-15:00",
        "15:00-16:00", "16:00-17:00", "17:00-18:00", "18:00-19:00",
        "19:00-20:00", "20:00-21:00", "21:00-22:00"
    )

    private val mapaAsientos = arrayOf(
        intArrayOf(0, 0, 1, 1, 0, 1),
        intArrayOf(0, 0, 1, 1, 1, 1),
        intArrayOf(0, 1, 1, 1, 1, 1),
        intArrayOf(0, 1, 1, 1, 1, 1),
        intArrayOf(0, 1, 1, 1, 1, 1),
        intArrayOf(0, 1, 1, 1, 1, 1),
        intArrayOf(0, 1, 1, 1, 1, 1),
        intArrayOf(1, 1, 1, 1, 1, 1)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_computo_admin)

        gridLayout = findViewById(R.id.gridComputadoras)
        spinnerHorarios = findViewById(R.id.spinnerHorariosAdmin)

        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, bloquesHorarios)
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerHorarios.adapter = adapterSpinner

        generarCuadriculaDinamica()

        spinnerHorarios.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                horaActualSeleccionada = bloquesHorarios[position]
                conectarABloqueHorario(horaActualSeleccionada)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun generarCuadriculaDinamica() {
        var pcCounter = 1
        val inflater = LayoutInflater.from(this)

        for (fila in mapaAsientos.indices) {
            for (columna in mapaAsientos[fila].indices) {
                val viewItem = inflater.inflate(R.layout.item_pc_estado, gridLayout, false) as LinearLayout
                val ivIcono = viewItem.findViewById<ImageView>(R.id.ivIconoPC)
                val tvNumero = viewItem.findViewById<TextView>(R.id.tvNumeroPC)

                val params = GridLayout.LayoutParams().apply {
                    width = GridLayout.LayoutParams.WRAP_CONTENT
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    rowSpec = GridLayout.spec(fila)
                    columnSpec = GridLayout.spec(columna)
                    val marginBase = 4
                    val marginPasillo = 35
                    val marginStart = if (columna == 2 || columna == 4) marginPasillo else marginBase
                    setMargins(marginStart, marginBase, marginBase, marginBase)
                }
                viewItem.layoutParams = params

                if (mapaAsientos[fila][columna] == 1) {
                    val pcId = "PC-${pcCounter.toString().padStart(2, '0')}"
                    tvNumero.text = pcCounter.toString()
                    iconosViews[pcId] = ivIcono

                    viewItem.setOnClickListener {
                        abrirMenuAdmin(pcId)
                    }
                    pcCounter++
                } else {
                    viewItem.visibility = View.INVISIBLE
                    viewItem.isClickable = false
                }
                gridLayout.addView(viewItem)
            }
        }
    }

    private fun conectarABloqueHorario(bloqueHora: String) {
        firebaseListener?.let { databaseRef.removeEventListener(it) }

        databaseRef = FirebaseDatabase.getInstance().getReference("centro_computo/horarios/$bloqueHora")

        firebaseListener = databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    inicializarBloqueHorarioLimpio(bloqueHora)
                    return
                }

                listaComputadoras.clear()
                for (data in snapshot.children) {
                    val pc = data.getValue(Computadora::class.java)
                    if (pc != null) {
                        listaComputadoras[pc.id] = pc
                        actualizarColorIcono(pc)
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ComputoAdminActivity, "Error de red", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun actualizarColorIcono(pc: Computadora) {
        val ivIcono = iconosViews[pc.id] ?: return
        val colorRes = when (pc.estado) {
            "disponible" -> R.color.estado_disponible
            "apartada" -> R.color.estado_apartada
            "ocupada" -> R.color.estado_ocupada
            else -> R.color.gris_borde
        }
        ivIcono.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, colorRes))
    }

    private fun abrirMenuAdmin(pcId: String) {
        val pc = listaComputadoras[pcId] ?: return
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Gestión de $pcId ($horaActualSeleccionada)")

        when (pc.estado) {
            "apartada" -> {
                builder.setMessage("⚠️ MAQUINA RESERVADA POR UN ALUMNO.\n\n" +
                        "Alumno: ${pc.numControl}\n" +
                        "Horario: ${pc.horaReserva}\n\n" +
                        "No se puede modificar una reserva estudiantil activa.")
                builder.setPositiveButton("Entendido", null)
            }
            "ocupada" -> {
                builder.setMessage("La máquina está marcada como OCUPADA por el Administrador.")
                builder.setPositiveButton("Finalizar uso (Poner LIBRE)") { _, _ ->
                    cambiarEstadoBaseDatos(pcId, "disponible")
                }
                builder.setNegativeButton("Cerrar", null)
            }
            "disponible" -> {
                builder.setMessage("La máquina está LIBRE en este horario.")
                builder.setPositiveButton("Marcar como OCUPADA (Forzar)") { _, _ ->
                    cambiarEstadoBaseDatos(pcId, "ocupada")
                }
                builder.setNegativeButton("Cerrar", null)
            }
        }
        builder.show()
    }

    private fun cambiarEstadoBaseDatos(pcId: String, nuevoEstado: String) {
        val pcActualizada = Computadora(pcId, nuevoEstado, "", horaActualSeleccionada, "")
        databaseRef.child(pcId).setValue(pcActualizada).addOnSuccessListener {
            Toast.makeText(this, "Estado actualizado para este bloque", Toast.LENGTH_SHORT).show()
        }
    }

    private fun inicializarBloqueHorarioLimpio(bloqueHora: String) {
        for (i in 1..38) {
            val pcId = "PC-${i.toString().padStart(2, '0')}"
            val nuevaPc = Computadora(pcId, "disponible", "", bloqueHora, "")
            databaseRef.child(pcId).setValue(nuevaPc)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        firebaseListener?.let { databaseRef.removeEventListener(it) }
    }
}