package com.example.aplicatie_tenis

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicatie_tenis.model.Meci

class MeciAdapter(
    private var listaMeciuri: List<Meci>,
    private val onDeleteClick: (Meci) -> Unit,
    private val onEditClick: (Meci) -> Unit) : RecyclerView.Adapter<MeciAdapter.MeciViewHolder>() {

    // 1. ViewHolder-ul: "Cârligele" noastre pentru elementele din item_meci.xml
    class MeciViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNume: TextView = view.findViewById(R.id.txtNumeMeci)
        val txtTurneu: TextView = view.findViewById(R.id.txtDetaliiTurneu)
        val txtTerenData: TextView = view.findViewById(R.id.txtDetaliiTeren)
        val btnDelete: Button = view.findViewById(R.id.btnDeleteMatch)
        val btnEdit: Button = view.findViewById(R.id.btnEditMatch)
    }

    // 2. onCreateViewHolder: Creează un rând nou (biscuitul) folosind matrița
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MeciViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_meci, parent, false)
        return MeciViewHolder(view)
    }

    // 3. onBindViewHolder: Lipim datele dintr-un meci real pe "cârligele" de mai sus
    override fun onBindViewHolder(holder: MeciViewHolder, position: Int) {
        val meciCurent = listaMeciuri[position]

        holder.txtNume.text = meciCurent.numeMeci
        holder.txtTurneu.text = "Turneu: ${meciCurent.turneu.nume}"
        holder.txtTerenData.text = "Teren: ${meciCurent.teren.nume} | Data: ${meciCurent.data}, ${meciCurent.ora}"


        holder.btnDelete.setOnClickListener {
            onDeleteClick(meciCurent)
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(meciCurent)
        }
    }

    // 4. Câte elemente avem în total?
    override fun getItemCount() = listaMeciuri.size

    // Funcție utilă pentru a actualiza lista când vin datele de la server
    fun updateData(nouaLista: List<Meci>) {
        listaMeciuri = nouaLista
        notifyDataSetChanged() // Îi spune listei să se redeseneze
    }
}