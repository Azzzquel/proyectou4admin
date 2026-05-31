package com.example.proyectou4admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class QuejaAdminAdapter(
    private var quejasList: List<Queja>,
    private val onMarcarAtendida: (Queja) -> Unit
) : RecyclerView.Adapter<QuejaAdminAdapter.QuejaViewHolder>() {

    class QuejaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvRemitente: TextView = itemView.findViewById(R.id.tvRemitenteQueja)
        val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcionQueja)
        val tvEstatus: TextView = itemView.findViewById(R.id.tvBadgeEstatusQueja)
        val tvFecha: TextView = itemView.findViewById(R.id.tvFechaQueja)
        val btnAtendida: Button = itemView.findViewById(R.id.btnMarcarAtendida)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuejaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_queja_admin, parent, false)
        return QuejaViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuejaViewHolder, position: Int) {
        val queja = quejasList[position]

        holder.tvRemitente.text = queja.remitente
        holder.tvDescripcion.text = queja.descripcion
        holder.tvFecha.text = queja.fecha

        if (queja.estatus == "pendiente") {
            holder.tvEstatus.text = "PENDIENTE"
            holder.tvEstatus.setBackgroundResource(R.drawable.bg_badge_pendiente)
            holder.btnAtendida.visibility = View.VISIBLE
        } else {
            holder.tvEstatus.text = "ATENDIDA"
            holder.tvEstatus.setBackgroundResource(R.drawable.bg_badge_atendida)
            holder.btnAtendida.visibility = View.GONE
        }

        holder.btnAtendida.setOnClickListener {
            onMarcarAtendida(queja)
        }
    }

    override fun getItemCount(): Int = quejasList.size

    fun actualizarLista(nuevaLista: List<Queja>) {
        quejasList = nuevaLista
        notifyDataSetChanged()
    }
}