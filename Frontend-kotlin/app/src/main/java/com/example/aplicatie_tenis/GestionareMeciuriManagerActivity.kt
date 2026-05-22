package com.example.aplicatie_tenis

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicatie_tenis.network.RetrofitClient
import kotlinx.coroutines.launch
import com.example.aplicatie_tenis.model.Arbitru
import com.example.aplicatie_tenis.adapter.MeciAdapter

class GestionareMeciuriManagerActivity : AppCompatActivity() {

    private lateinit var rvMeciuri: RecyclerView
    private lateinit var meciAdapter: MeciAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gestionare_meciuri_manager)

        // 1. Inițializăm RecyclerView-ul din XML
        rvMeciuri = findViewById(R.id.rvMeciuri)

        // 2. Îi spunem listei cum să se așeze (Vertical, unul sub altul)
        rvMeciuri.layoutManager = LinearLayoutManager(this)

        // 3. Inițializăm Adapter-ul cu o listă goală la început
        meciAdapter = MeciAdapter(
            emptyList(),
            { meciDeSters ->
                // Aici se execută ce am făcut data trecută pentru ștergere
                mostrarDialogConfirmare(meciDeSters)
            },
            { meciDeEditat ->
                // AICI ESTE LOGICA NOUĂ PENTRU MODIFICARE:
                val intent = android.content.Intent(this, ModificaMeciActivity::class.java)

                // Trimitem toate datele meciului actual către formular
                intent.putExtra("ID_MECI", meciDeEditat.id)
                intent.putExtra("NUME", meciDeEditat.numeMeci)
                intent.putExtra("DATA", meciDeEditat.data)
                intent.putExtra("ORA", meciDeEditat.ora)
                intent.putExtra("LOCURI", meciDeEditat.locuriDisponibile)
                intent.putExtra("PUNCTE", meciDeEditat.puncteATPminime)
                intent.putExtra("ID_TURNEU", meciDeEditat.turneu.id)
                intent.putExtra("ID_TEREN", meciDeEditat.teren.id)

                startActivity(intent)
            },
            { meciPentruArbitru ->
                incarcaArbitriSiArataDialog(meciPentruArbitru)
            }
        )
        rvMeciuri.adapter = meciAdapter

        // 4. Chemăm funcția care aduce datele de la server
        incarcaMeciuriDeLaServer()

        val btnAdd = findViewById<Button>(R.id.btnAddMatch)
        btnAdd.setOnClickListener {
            val intent = android.content.Intent(this, AdaugareMeciActivity::class.java)
            startActivity(intent)
        }

        val btnAddTournament = findViewById<Button>(R.id.btnAddTournament)
        btnAddTournament.setOnClickListener {
            val intent = android.content.Intent(this, AdaugareTurneuActivity::class.java)
            startActivity(intent)
        }

        val btnToggleTurnee = findViewById<TextView>(R.id.btnToggleTurnee)
        val txtListaTurnee = findViewById<TextView>(R.id.txtListaTurnee)
        val btnToggleTerenuri = findViewById<TextView>(R.id.btnToggleTerenuri)
        val txtListaTerenuri = findViewById<TextView>(R.id.txtListaTerenuri)

        // Logica de click pentru Turnee
        btnToggleTurnee.setOnClickListener {
            if (txtListaTurnee.visibility == android.view.View.GONE) {
                txtListaTurnee.visibility = android.view.View.VISIBLE
                btnToggleTurnee.text = "▲ ASCUNDE TURNEELE"
            } else {
                txtListaTurnee.visibility = android.view.View.GONE
                btnToggleTurnee.text = "▼ VEZI TURNEE DISPONIBILE"
            }
        }

        btnToggleTerenuri.setOnClickListener {
            if (txtListaTerenuri.visibility == android.view.View.GONE) {
                txtListaTerenuri.visibility = android.view.View.VISIBLE
                btnToggleTerenuri.text = "▲ ASCUNDE TERENURILE"
            } else {
                txtListaTerenuri.visibility = android.view.View.GONE
                btnToggleTerenuri.text = "▼ VEZI TERENURI DISPONIBILE"
            }
        }
    }

    private fun incarcaMeciuriDeLaServer() {
        lifecycleScope.launch {
            try {
                // Chemăm ruta GET /api/meciuri pe care am definit-o în TennisApiService
                val response = RetrofitClient.instance.getToateMeciurile()

                if (response.isSuccessful && response.body() != null) {
                    val listaDeMeciuri = response.body()!!

                    // Trimitem meciurile reale către Adapter
                    meciAdapter.updateData(listaDeMeciuri)
                } else {
                    Toast.makeText(this@GestionareMeciuriManagerActivity, "Eroare la descărcarea meciurilor", Toast.LENGTH_SHORT).show()
                }
                // 2. Încărcăm TURNEELE (Pentru legenda ascunsă)
                val resTurnee = RetrofitClient.instance.getToateTurneele()
                if (resTurnee.isSuccessful) {
                    val textTurnee = resTurnee.body()?.joinToString("\n") { "ID ${it.id} - ${it.nume}" }
                    findViewById<TextView>(R.id.txtListaTurnee).text = textTurnee ?: "Niciun turneu disponibil"
                }

                // 3. Încărcăm TERENURILE (Pentru legenda ascunsă)
                val resTerenuri = RetrofitClient.instance.getToateTerenurile()
                if (resTerenuri.isSuccessful) {
                    val textTerenuri = resTerenuri.body()?.joinToString("\n") { "ID ${it.id} - ${it.nume} (${it.locatie})" }
                    findViewById<TextView>(R.id.txtListaTerenuri).text = textTerenuri ?: "Niciun teren disponibil"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@GestionareMeciuriManagerActivity, "Eroare rețea: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        incarcaMeciuriDeLaServer() // Reîmprospătăm lista automat
    }

    private fun mostrarDialogConfirmare(meci: com.example.aplicatie_tenis.model.Meci) {
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Confirmare Ștergere")
        builder.setMessage("Ești sigur că vrei să ștergi meciul '${meci.numeMeci}'?")

        builder.setPositiveButton("DA") { _, _ ->
            executaStergere(meci)
        }

        builder.setNegativeButton("NU") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }

    private fun executaStergere(meci: com.example.aplicatie_tenis.model.Meci) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.stergeMeci(meci.id)
                if (response.isSuccessful) {
                    Toast.makeText(this@GestionareMeciuriManagerActivity, "Meciul '${meci.numeMeci}' a fost șters", Toast.LENGTH_SHORT).show()
                    incarcaMeciuriDeLaServer() // Reîmprospătăm lista instant
                } else {
                    Toast.makeText(this@GestionareMeciuriManagerActivity, "Eroare la ștergere", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@GestionareMeciuriManagerActivity, "Eroare rețea", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Functia cere arbitrii de la server si deschide dialogul
    private fun incarcaArbitriSiArataDialog(meci: com.example.aplicatie_tenis.model.Meci) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getTotiArbitrii()

                if (response.isSuccessful && response.body() != null) {
                    val listaArbitri = response.body()!!
                    arataDialogSelectieArbitri(meci, listaArbitri)
                } else {
                    Toast.makeText(this@GestionareMeciuriManagerActivity, "Nu am putut incarca arbitrii", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@GestionareMeciuriManagerActivity, "Eroare retea arbitri: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    //Functia deseneaza fereastra cu casute de bifat
    private fun arataDialogSelectieArbitri(meci: com.example.aplicatie_tenis.model.Meci, totiArbitrii: List<Arbitru>) {
        //Formatam numele pentru afisare in lista: "Nume (X ani exp)"
        val numeArbitriArray = totiArbitrii.map { "${it.nume} (${it.aniExperienta} ani)" }.toTypedArray()

        //Un vector in care tinem minte care e bifat si care nu
        val selectati = BooleanArray(totiArbitrii.size)

        //Pre-bifam arbitrii care sunt DEJA asociati acestui meci
        for (i in totiArbitrii.indices) {
            if (meci.arbitri.any { it.id == totiArbitrii[i].id }) {
                selectati[i] = true
            }
        }

        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Asociaza Arbitri")

        //Face lista cu Checkbox-uri
        builder.setMultiChoiceItems(numeArbitriArray, selectati) { _, pozitie, esteBifat ->
            selectati[pozitie] = esteBifat // Actualizam starea daca managerul bifeaza/debifeaza
        }

        builder.setPositiveButton("Salveaza") { _, _ ->
            //Cand da save, adunam ID-urile tuturor celor bifati
            val idUriTrimiseLaServer = mutableListOf<Long>()
            for (i in selectati.indices) {
                if (selectati[i]) {
                    idUriTrimiseLaServer.add(totiArbitrii[i].id)
                }
            }
            //Trimitem noile date la server
            salveazaArbitriiPeServer(meci.id, idUriTrimiseLaServer)
        }

        builder.setNegativeButton("Anuleaza", null)
        builder.create().show()
    }

    //Functia trimite id-urile catre Spring Boot
    private fun salveazaArbitriiPeServer(idMeci: Long, idUriArbitri: List<Long>) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.asociazaArbitriLaMeci(idMeci, idUriArbitri)
                if (response.isSuccessful) {
                    Toast.makeText(this@GestionareMeciuriManagerActivity, "Arbitri salvati!", Toast.LENGTH_SHORT).show()
                    incarcaMeciuriDeLaServer() // Reincarcam lista de meciuri ca sa se actualizeze UI-ul
                } else {
                    Toast.makeText(this@GestionareMeciuriManagerActivity, "Eroare la salvare arbitri", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@GestionareMeciuriManagerActivity, "Eroare retea: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}