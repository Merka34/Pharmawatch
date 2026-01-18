package com.booblitic.pharmawatch.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.booblitic.pharmawatch.R
import com.booblitic.pharmawatch.data.Medicamento

class MedicamentoAdapter(
    private var medicamentos: List<Medicamento> = emptyList(),
    private val onEdit: (Medicamento) -> Unit,
    private val onDelete: (Medicamento) -> Unit
) : RecyclerView.Adapter<MedicamentoAdapter.MedicamentoViewHolder>() {

    inner class MedicamentoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nombreTextView: TextView = itemView.findViewById(R.id.medicamento_nombre)
        private val horaTextView: TextView = itemView.findViewById(R.id.medicamento_hora)
        private val dosisTextView: TextView = itemView.findViewById(R.id.medicamento_dosis)
        private val notasTextView: TextView = itemView.findViewById(R.id.medicamento_notas)
        private val editButton: Button = itemView.findViewById(R.id.btn_edit)
        private val deleteButton: Button = itemView.findViewById(R.id.btn_delete)

        fun bind(medicamento: Medicamento) {
            nombreTextView.text = medicamento.nombre
            horaTextView.text = "Hora: ${medicamento.hora}"
            dosisTextView.text = "Dosis: ${medicamento.dosis}"
            notasTextView.text = if (medicamento.notas.isNotEmpty()) "Notas: ${medicamento.notas}" else ""
            notasTextView.visibility = if (medicamento.notas.isNotEmpty()) View.VISIBLE else View.GONE

            editButton.setOnClickListener { onEdit(medicamento) }
            deleteButton.setOnClickListener { onDelete(medicamento) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicamentoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medicamento, parent, false)
        return MedicamentoViewHolder(view)
    }

    override fun onBindViewHolder(holder: MedicamentoViewHolder, position: Int) {
        holder.bind(medicamentos[position])
    }

    override fun getItemCount() = medicamentos.size

    fun updateList(newList: List<Medicamento>) {
        medicamentos = newList
        notifyDataSetChanged()
    }
}
