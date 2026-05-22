package com.example.aplicatie_tenis.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicatie_tenis.model.Meci
import com.example.aplicatie_tenis.R

class MeciAdapter(
    private var listaMeciuri: List<Meci>,
    private val onDeleteClick: (Meci) -> Unit,
    private val onEditClick: (Meci) -> Unit,
    private val onAssignRefereeClick: (Meci) -> Unit
) : RecyclerView.Adapter<MeciAdapter.MeciViewHolder>() {

    class MeciViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNume: TextView = view.findViewById(R.id.txtNumeMeci)
        val txtTurneu: TextView = view.findViewById(R.id.txtDetaliiTurneu)
        val txtTerenData: TextView = view.findViewById(R.id.txtDetaliiTeren)

        val txtNumeArbitru: TextView = view.findViewById(R.id.txtNumeArbitru)
        val btnAssignReferee: Button = view.findViewById(R.id.btnAssignReferee)

        val btnDelete: Button = view.findViewById(R.id.btnDeleteMatch)
        val btnEdit: Button = view.findViewById(R.id.btnEditMatch)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MeciViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_meci, parent, false)
        return MeciViewHolder(view)
    }

    override fun onBindViewHolder(holder: MeciViewHolder, position: Int) {
        val meciCurent = listaMeciuri[position]

        holder.txtNume.text = meciCurent.numeMeci
        holder.txtTurneu.text = "Turneu: ${meciCurent.turneu.nume}"
        holder.txtTerenData.text = "Teren: ${meciCurent.teren.nume} | Data: ${meciCurent.data}, ${meciCurent.ora}"

        if (meciCurent.arbitri.isEmpty()) {
            holder.txtNumeArbitru.text = "NEATRIBUIT"
            holder.txtNumeArbitru.setTextColor(Color.parseColor("#D32F2F")) // Rosu
        } else {
            //Daca are arbitri, le lipim numele cu virgula intre ele
            val numeArbitri = meciCurent.arbitri.joinToString(", ") { it.nume }
            holder.txtNumeArbitru.text = numeArbitri
            holder.txtNumeArbitru.setTextColor(Color.parseColor("#1A4314")) // Verde
        }

        // Click pe butonul de arbitru
        holder.btnAssignReferee.setOnClickListener {
            onAssignRefereeClick(meciCurent)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClick(meciCurent)
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(meciCurent)
        }
    }

    override fun getItemCount() = listaMeciuri.size

    fun updateData(nouaLista: List<Meci>) {
        listaMeciuri = nouaLista
        notifyDataSetChanged()
    }
}