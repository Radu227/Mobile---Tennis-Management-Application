package com.example.aplicatie_tenis.adapter

import android.graphics.Color
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicatie_tenis.R
import com.example.aplicatie_tenis.model.Inscriere
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

class InscriereManagerAdapter(
    private var listaInscrieri: List<Inscriere>,
    private val onAcceptClick: (Inscriere) -> Unit,
    private val onRejectClick: (Inscriere) -> Unit
) : RecyclerView.Adapter<InscriereManagerAdapter.ManagerViewHolder>() {

    class ManagerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNumeJucator: TextView = view.findViewById(R.id.tvNumeJucatorInscriere)
        val tvNumeMeci: TextView = view.findViewById(R.id.tvNumeMeciManager)
        val tvStatus: TextView = view.findViewById(R.id.tvStatusManager)
        val tvCronometru: TextView = view.findViewById(R.id.tvCronometruManager)
        val layoutButoane: LinearLayout = view.findViewById(R.id.layoutButoaneManager)
        val btnAccepta: Button = view.findViewById(R.id.btnAccepta)
        val btnRespinge: Button = view.findViewById(R.id.btnRespinge)

        var countDownTimer: CountDownTimer? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ManagerViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_inscriere_manager, parent, false)
        return ManagerViewHolder(view)
    }

    override fun onBindViewHolder(holder: ManagerViewHolder, position: Int) {
        val inscriere = listaInscrieri[position]

        holder.tvNumeJucator.text = "Jucator: ${inscriere.jucator.username} (ATP: ${inscriere.jucator.puncteAtp})"
        holder.tvNumeMeci.text = "Meci: ${inscriere.meci.numeMeci}"
        holder.tvStatus.text = "Status: ${inscriere.status}"

        holder.countDownTimer?.cancel()

        // 1. DEFAULT: Ascundem tot. Asta previne bug-ul cand dai scroll sau reintri in pagina
        holder.tvCronometru.visibility = View.GONE
        holder.layoutButoane.visibility = View.GONE

        // 2. VERIFICARE: uppercase() elimina problema diferentelor gen "Respins" vs "RESPINS"
        when (inscriere.status.uppercase()) {
            "ACCEPTAT" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#1A4314"))
            }
            "IN_ASTEPTARE" -> {
                holder.tvStatus.setTextColor(Color.parseColor("#FF9800"))
                holder.tvCronometru.visibility = View.VISIBLE
                holder.layoutButoane.visibility = View.VISIBLE

                // Folosim calculul de la server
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
                            holder.layoutButoane.visibility = View.GONE
                        }
                    }.start()
                } else {
                    holder.tvStatus.text = "Status: RESPINS"
                    holder.tvStatus.setTextColor(Color.parseColor("#D32F2F"))
                    holder.tvCronometru.visibility = View.GONE
                    holder.layoutButoane.visibility = View.GONE
                }
            }
            // 3. Orice alt status in afara de ACCEPTAT si IN_ASTEPTARE intra aici
            else -> {
                holder.tvStatus.setTextColor(Color.parseColor("#D32F2F"))
            }
        }

        holder.btnAccepta.setOnClickListener { onAcceptClick(inscriere) }
        holder.btnRespinge.setOnClickListener { onRejectClick(inscriere) }
    }

    override fun getItemCount(): Int = listaInscrieri.size

    fun updateData(nouaLista: List<Inscriere>) {
        listaInscrieri = nouaLista
        notifyDataSetChanged()
    }
}