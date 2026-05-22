package com.example.aplicatie_tenis

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicatie_tenis.adapter.InscriereManagerAdapter
import com.example.aplicatie_tenis.network.RetrofitClient
import kotlinx.coroutines.launch

class InscrieriManagerActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: InscriereManagerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inscrieri_manager)

        recyclerView = findViewById(R.id.recyclerViewInscrieriManager)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Initializam adapterul si ii spunem ce sa faca cand managerul apasa butoanele
        adapter = InscriereManagerAdapter(
            listaInscrieri = emptyList(),
            onAcceptClick = { inscriere ->
                schimbaStatus(inscriere.id, "ACCEPTAT")
            },
            onRejectClick = { inscriere ->
                schimbaStatus(inscriere.id, "RESPINSA")
            }
        )

        recyclerView.adapter = adapter

        // Incarcam datele imediat ce se deschide ecranul
        incarcaToateInscrierile()
    }

    private fun incarcaToateInscrierile() {
        lifecycleScope.launch {
            try {
                // Cerem absolut toate inscrierile de la server
                val response = RetrofitClient.instance.getToateInscrierile()

                if (response.isSuccessful && response.body() != null) {
                    val toateInscrierile = response.body()!!

                    // SORTARE: Punem cererile "IN_ASTEPTARE" primele in lista
                    val inscrieriSortate = toateInscrierile.sortedBy {
                        if (it.status == "IN_ASTEPTARE") 0 else 1
                    }

                    adapter.updateData(inscrieriSortate)
                } else {
                    Toast.makeText(this@InscrieriManagerActivity, "Eroare la preluarea cererilor", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@InscrieriManagerActivity, "Eroare retea: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun schimbaStatus(inscriereId: Long, noulStatus: String) {
        lifecycleScope.launch {
            try {
                // Trimitem decizia catre Spring Boot
                val response = RetrofitClient.instance.schimbaStatusInscriere(inscriereId, noulStatus)

                if (response.isSuccessful) {
                    Toast.makeText(this@InscrieriManagerActivity, "Cerere actualizata cu succes!", Toast.LENGTH_SHORT).show()
                    // Dupa ce am actualizat o cerere, reincarcam toata lista ca sa vedem modificarile
                    incarcaToateInscrierile()
                } else {
                    Toast.makeText(this@InscrieriManagerActivity, "Nu s-a putut schimba statusul", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@InscrieriManagerActivity, "Eroare server: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}