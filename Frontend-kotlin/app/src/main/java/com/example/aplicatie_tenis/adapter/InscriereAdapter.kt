package com.example.aplicatie_tenis.adapter

import android.graphics.Color
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicatie_tenis.R
import com.example.aplicatie_tenis.model.Inscriere
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

class InscriereAdapter(private var listaInscrieri: List<Inscriere>) :
    RecyclerView.Adapter<InscriereAdapter.InscriereViewHolder>() {

    class InscriereViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNumeMeci: TextView = view.findViewById(R.id.tvNumeMeciInscriere)
        val tvStatus: TextView = view.findViewById(R.id.tvStatusInscriere)
        val tvCronometru: TextView = view.findViewById(R.id.tvCronometru)
        var countDownTimer: CountDownTimer? = null // Tinem minte timer-ul ca sa-l oprim daca dam scroll
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InscriereViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_inscriere, parent, false)
        return InscriereViewHolder(view)
    }

    override fun onBindViewHolder(holder: InscriereViewHolder, position: Int) {
        val inscriere = listaInscrieri[position]

        holder.tvNumeMeci.text = inscriere.meci.numeMeci
        holder.tvStatus.text = "Status: ${inscriere.status}"

        holder.countDownTimer?.cancel()

        // DEFAULT: Timerul e ascuns
        holder.tvCronometru.visibility = View.GONE

        when (inscriere.status.uppercase()) {
            "ACCEPTAT" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#1A4314"))
            }
            "IN_ASTEPTARE" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#FF9800"))
                holder.tvCronometru.visibility = View.VISIBLE

                // Folosim direct ce ne-a calculat serverul!
                val secundeRamase = 30 - inscriere.secundeTrecute

                if (secundeRamase > 0) {
                    holder.countDownTimer = object : CountDownTimer(secundeRamase * 1000, 1000) {
                        override fun onTick(millisUntilFinished: Long) {
                            val sec = millisUntilFinished / 1000
                            holder.tvCronometru.text = "Timp ramas: ${sec}s"
                        }
                        override fun onFinish() {
                            holder.tvStatus.text = "Status: RESPINS"
                            holder.tvStatus.setTextColor(Color.parseColor("#D32F2F"))
                            holder.tvCronometru.visibility = View.GONE
                        }
                    }.start()
                } else {
                    holder.tvStatus.text = "Status: RESPINS"
                    holder.tvStatus.setTextColor(Color.parseColor("#D32F2F"))
                    holder.tvCronometru.visibility = View.GONE
                }
            }
            else -> {
                holder.tvStatus.setTextColor(Color.parseColor("#D32F2F"))
            }
        }
    }

    override fun getItemCount(): Int = listaInscrieri.size

    fun updateData(nouaLista: List<Inscriere>) {
        listaInscrieri = nouaLista
        notifyDataSetChanged()
    }
}