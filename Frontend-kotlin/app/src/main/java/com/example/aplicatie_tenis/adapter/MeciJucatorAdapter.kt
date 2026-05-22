package com.example.aplicatie_tenis.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicatie_tenis.R
import com.example.aplicatie_tenis.model.Meci

class MeciJucatorAdapter(
    private var listaMeciuri: List<Meci>,
    private val onItemClick: (Meci) -> Unit) :
    RecyclerView.Adapter<MeciJucatorAdapter.MeciViewHolder>() {

    // 1. ViewHolder-ul: "Cârligele" noastre pentru elementele din item_meci_jucator.xml
    class MeciViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtMatchName: TextView = view.findViewById(R.id.txtMatchName)
        val txtTournamentName: TextView = view.findViewById(R.id.txtTournamentName)
        val txtCourtName: TextView = view.findViewById(R.id.txtCourtName)
        val txtMatchDate: TextView = view.findViewById(R.id.txtMatchDate)
        val txtAvailableSpots: TextView = view.findViewById(R.id.txtAvailableSpots)
        val txtMinAtp: TextView = view.findViewById(R.id.txtMinAtp)
    }

    // 2. onCreateViewHolder: Creează un rând nou folosind matrița
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MeciViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_meci_jucator, parent, false)
        return MeciViewHolder(view)
    }

    // 3. onBindViewHolder: Lipim datele dintr-un meci real
    override fun onBindViewHolder(holder: MeciViewHolder, position: Int) {
        val meciCurent = listaMeciuri[position]

        // Preluam datele exact asa cum sunt in Meci.kt si in MeciAdapter.kt
        holder.txtMatchName.text = meciCurent.numeMeci
        holder.txtTournamentName.text = "Turneu: ${meciCurent.turneu.nume}"
        holder.txtCourtName.text = "Teren: ${meciCurent.teren.nume}"
        holder.txtMatchDate.text = "📅 ${meciCurent.data}, ${meciCurent.ora}"
        holder.txtMinAtp.text = "Min: ${meciCurent.puncteATPminime} ATP"

        // Logica pentru locuri ramase: se face rosu daca mai e 1 loc disponibil (sau zero)
        holder.txtAvailableSpots.text = "Locuri: ${meciCurent.locuriDisponibile}"
        if (meciCurent.locuriDisponibile <= 1) {
            holder.txtAvailableSpots.setTextColor(Color.parseColor("#D32F2F")) // Rosu
        } else {
            holder.txtAvailableSpots.setTextColor(Color.parseColor("#1A4314")) // Verde inchis
        }

        holder.itemView.setOnClickListener {
            onItemClick(meciCurent)
        }
    }

    // 4. Câte elemente avem în total?
    override fun getItemCount() = listaMeciuri.size

    // Funcție utilă pentru a actualiza lista când vin datele de la server
    fun updateData(nouaLista: List<Meci>) {
        listaMeciuri = nouaLista
        notifyDataSetChanged()
    }
}