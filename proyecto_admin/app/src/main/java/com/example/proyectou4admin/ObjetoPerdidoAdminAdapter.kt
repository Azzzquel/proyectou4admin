package com.example.proyectou4admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ObjetoPerdidoAdminAdapter(
    private var objetosList: List<ObjetoPerdido>,
    private val onMarcarEntregado: (ObjetoPerdido) -> Unit
) : RecyclerView.Adapter<ObjetoPerdidoAdminAdapter.ObjetoViewHolder>() {

    class ObjetoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombreObjeto)
        val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcionObjeto)
        val tvEstatus: TextView = itemView.findViewById(R.id.tvBadgeEstatus)
        val tvRol: TextView = itemView.findViewById(R.id.tvBadgeRol)
        val tvFecha: TextView = itemView.findViewById(R.id.tvFechaObjeto)
        val btnEntregado: Button = itemView.findViewById(R.id.btnMarcarEntregado)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ObjetoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_objeto_perdido, parent, false)
        return ObjetoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ObjetoViewHolder, position: Int) {
        val objeto = objetosList[position]

        holder.tvNombre.text = objeto.nombre_objeto
        holder.tvDescripcion.text = objeto.descripcion
        holder.tvFecha.text = objeto.fecha

        // Lógica visual del Badge de Rol
        if (objeto.rol_publicador == "admin") {
            holder.tvRol.text = "Por: Administración"
        } else {
            holder.tvRol.text = "Por: Estudiante (${objeto.id_publicador})"
        }

        // Lógica visual del estatus y del botón de entrega
        if (objeto.estatus == "perdido") {
            holder.tvEstatus.text = "PERDIDO"
            holder.tvEstatus.setBackgroundResource(R.drawable.bg_badge_perdido)
            holder.btnEntregado.visibility = View.VISIBLE // El admin puede marcarlo como entregado
        } else {
            holder.tvEstatus.text = "ENTREGADO"
            holder.tvEstatus.setBackgroundResource(R.drawable.bg_badge_entregado)
            holder.btnEntregado.visibility = View.GONE // Si ya se entregó, ocultamos el botón
        }

        // Evento click del botón
        holder.btnEntregado.setOnClickListener {
            onMarcarEntregado(objeto)
        }
    }

    override fun getItemCount(): Int = objetosList.size

    // Función para actualizar la lista en tiempo real
    fun actualizarLista(nuevaLista: List<ObjetoPerdido>) {
        objetosList = nuevaLista
        notifyDataSetChanged()
    }
}