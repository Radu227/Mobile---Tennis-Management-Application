package com.example.aplicatie_tenis

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicatie_tenis.adapter.MeciJucatorAdapter
import com.example.aplicatie_tenis.model.Meci
import com.example.aplicatie_tenis.network.RetrofitClient
import kotlinx.coroutines.launch

class VizualizareMeciuriActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MeciJucatorAdapter
    private lateinit var btnInscriere: Button
    private lateinit var etFiltruAtp: EditText
    private lateinit var btnAplicaFiltru: Button

    // Declaram variabilele sus, dar le vom da valoarea reala in onCreate
    private var myJucatorId: Long = 1L
    private var myPuncteAtp: Int = 0
    private var myNume: String = ""

    private var meciSelectat: Meci? = null
    private var listaMeciuriNeinscrise: List<Meci> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vizualizare_meciuri)

        // 1. EXTRAGEM DATELE REALE DIN INTENT
        myJucatorId = intent.getLongExtra("USER_ID", 1L)
        myNume = intent.getStringExtra("USER_NAME") ?: "Jucator"
        myPuncteAtp = intent.getIntExtra("USER_POINTS", 0)

        // 2. Initializare elemente vizuale
        val txtPlayerName = findViewById<TextView>(R.id.txtPlayerName)
        val txtPlayerAtp = findViewById<TextView>(R.id.txtPlayerAtp)
        btnInscriere = findViewById(R.id.btnInscriere)
        etFiltruAtp = findViewById(R.id.etFiltruAtp)
        btnAplicaFiltru = findViewById(R.id.btnAplicaFiltru)

        // AFISAM DATELE REALE ALE UTILIZATORULUI CONECTAT
        txtPlayerName.text = "Jucator: $myNume"
        txtPlayerAtp.text = "Puncte ATP: $myPuncteAtp"

        // 3. Initializare RecyclerView
        recyclerView = findViewById(R.id.recyclerViewMatches)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = MeciJucatorAdapter(emptyList()) { meci ->
            meciSelectat = meci
            Toast.makeText(this, "Ai selectat meciul: ${meci.numeMeci}", Toast.LENGTH_SHORT).show()
        }
        recyclerView.adapter = adapter

        // 4. Actiuni pe butoane
        btnInscriere.setOnClickListener {
            solicitaInscrierea()
        }

        btnAplicaFiltru.setOnClickListener {
            aplicaFiltruManual()
        }

        // 5. Incarcam datele
        incarcaMeciuriSiAscundeInscrise()
    }

    private fun aplicaFiltruManual() {
        val textIntrodus = etFiltruAtp.text.toString()

        if (textIntrodus.isEmpty()) {
            adapter.updateData(listaMeciuriNeinscrise)
            return
        }

        val atpCautat = textIntrodus.toIntOrNull()
        if (atpCautat != null) {
            val meciuriFiltrate = listaMeciuriNeinscrise.filter { it.puncteATPminime <= atpCautat }
            adapter.updateData(meciuriFiltrate)

            if(meciuriFiltrate.isEmpty()) {
                Toast.makeText(this, "Nu exista meciuri pentru acest filtru.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Introdu un numar valid!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun incarcaMeciuriSiAscundeInscrise() {
        lifecycleScope.launch {
            try {
                val responseMeciuri = RetrofitClient.instance.getToateMeciurile()
                val responseInscrieri = RetrofitClient.instance.getInscrieriJucator(myJucatorId)

                if (responseMeciuri.isSuccessful && responseInscrieri.isSuccessful) {
                    val toateMeciurile = responseMeciuri.body() ?: emptyList()
                    val inscrierileMele = responseInscrieri.body() ?: emptyList()

                    val idMeciuriInscrise = inscrierileMele.map { it.meci.id }

                    listaMeciuriNeinscrise = toateMeciurile.filter { meci ->
                        !idMeciuriInscrise.contains(meci.id) && meci.locuriDisponibile > 0
                    }

                    adapter.updateData(listaMeciuriNeinscrise)
                    etFiltruAtp.text.clear()

                } else {
                    Toast.makeText(this@VizualizareMeciuriActivity, "Eroare la preluarea datelor", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@VizualizareMeciuriActivity, "Problema de retea: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun solicitaInscrierea() {
        val meci = meciSelectat
        if (meci == null) {
            Toast.makeText(this, "Te rog selecteaza un meci din lista!", Toast.LENGTH_SHORT).show()
            return
        }

        if (myPuncteAtp < meci.puncteATPminime) {
            Toast.makeText(this, "Eroare: Iti trebuie minim ${meci.puncteATPminime} pct. ATP pentru a te inscrie!", Toast.LENGTH_LONG).show()
            return
        }

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.solicitaInscriere(myJucatorId, meci.id)
                if (response.isSuccessful) {
                    Toast.makeText(this@VizualizareMeciuriActivity, "Inscriere trimisa!", Toast.LENGTH_SHORT).show()
                    meciSelectat = null
                    incarcaMeciuriSiAscundeInscrise()
                } else {
                    Toast.makeText(this@VizualizareMeciuriActivity, "Nu s-a putut trimite cererea", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@VizualizareMeciuriActivity, "Eroare server: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}