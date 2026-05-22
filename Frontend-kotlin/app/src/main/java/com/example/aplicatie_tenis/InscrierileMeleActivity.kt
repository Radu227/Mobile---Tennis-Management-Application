package com.example.aplicatie_tenis

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aplicatie_tenis.adapter.InscriereAdapter
import com.example.aplicatie_tenis.network.RetrofitClient
import kotlinx.coroutines.launch

class InscrierileMeleActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: InscriereAdapter

    // Declaram variabila sus
    private var myJucatorId: Long = 1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inscrierile_mele)

        // 1. AICI citim datele din intent (dupa ce s-a creat ecranul)
        myJucatorId = intent.getLongExtra("USER_ID", 1L)

        // 2. Initializam lista
        recyclerView = findViewById(R.id.recyclerViewInscrieriJucator)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = InscriereAdapter(emptyList())
        recyclerView.adapter = adapter

        // 3. Aducem datele
        incarcaInscrierileMele()
    }

    private fun incarcaInscrierileMele() {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getInscrieriJucator(myJucatorId)

                if (response.isSuccessful && response.body() != null) {
                    val inscrierileMele = response.body()!!
                    adapter.updateData(inscrierileMele)
                } else {
                    Toast.makeText(this@InscrierileMeleActivity, "Nu s-au putut incarca inscrierile", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@InscrierileMeleActivity, "Problema de retea: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}