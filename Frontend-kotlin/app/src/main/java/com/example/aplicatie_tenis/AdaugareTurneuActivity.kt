package com.example.aplicatie_tenis

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aplicatie_tenis.model.Turneu
import com.example.aplicatie_tenis.network.RetrofitClient
import kotlinx.coroutines.launch

class AdaugareTurneuActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_adaugare_turneu)

        val etNume = findViewById<EditText>(R.id.etNumeTurneu)
        val etBuget = findViewById<EditText>(R.id.etBugetTurneu)
        val btnSalveaza = findViewById<Button>(R.id.btnSalveazaTurneu)

        btnSalveaza.setOnClickListener {
            val nume = etNume.text.toString().trim()
            val bugetStr = etBuget.text.toString().trim()

            // Validare Client
            if (nume.isEmpty() || bugetStr.isEmpty()) {
                Toast.makeText(this, "Toate câmpurile sunt obligatorii!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    val noulTurneu = Turneu(0, nume, bugetStr.toDouble())
                    val response = RetrofitClient.instance.adaugaTurneu(noulTurneu)

                    if (response.isSuccessful) {
                        Toast.makeText(this@AdaugareTurneuActivity, "Turneu adăugat cu succes!", Toast.LENGTH_SHORT).show()
                        finish() // Închide fereastra
                    } else {
                        // Afișează eroarea (ex: "Turneul există deja!")
                        val eroare = response.errorBody()?.string() ?: "Eroare necunoscută"
                        Toast.makeText(this@AdaugareTurneuActivity, eroare, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@AdaugareTurneuActivity, "Eroare rețea/format date", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}