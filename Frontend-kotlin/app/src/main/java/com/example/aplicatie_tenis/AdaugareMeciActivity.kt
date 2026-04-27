package com.example.aplicatie_tenis

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aplicatie_tenis.model.Meci
import com.example.aplicatie_tenis.model.Teren
import com.example.aplicatie_tenis.model.Turneu
import com.example.aplicatie_tenis.network.RetrofitClient
import kotlinx.coroutines.launch

class AdaugareMeciActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_adaugare_meci)

        val etNume = findViewById<EditText>(R.id.etNumeMeci)
        val etData = findViewById<EditText>(R.id.etDataMeci)
        val etOra = findViewById<EditText>(R.id.etOraMeci)
        val etLocuri = findViewById<EditText>(R.id.etLocuri)
        val etPuncte = findViewById<EditText>(R.id.etPuncte)
        val etIdTurneu = findViewById<EditText>(R.id.etIdTurneu)
        val etIdTeren = findViewById<EditText>(R.id.etIdTeren)
        val btnSalveaza = findViewById<Button>(R.id.btnSalveazaMeci)

        btnSalveaza.setOnClickListener {
            // 1. Luăm datele din câmpuri
            val nume = etNume.text.toString().trim()
            val dataStr = etData.text.toString().trim()
            val oraStr = etOra.text.toString().trim()
            val locuriStr = etLocuri.text.toString().trim()
            val puncteStr = etPuncte.text.toString().trim()
            val idTurneuStr = etIdTurneu.text.toString().trim()
            val idTerenStr = etIdTeren.text.toString().trim()

            // 2. Validare câmpuri goale (pe Client)
            if (nume.isEmpty() || dataStr.isEmpty() || oraStr.isEmpty() || idTurneuStr.isEmpty() || idTerenStr.isEmpty()) {
                Toast.makeText(this, "Toate câmpurile sunt obligatorii!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    // Creăm un obiect meci temporar (ID-ul va fi generat de server)
                    // Turneul și Terenul sunt goale acum, serverul le va popula folosind ID-urile
                    val noulMeci = Meci(0, nume, dataStr, oraStr, locuriStr.toInt(), puncteStr.toInt(),
                        Turneu(0, "", 0.0), Teren(0, "", "", 0))

                    val response = RetrofitClient.instance.adaugaMeci(
                        noulMeci,
                        idTurneuStr.toLong(),
                        idTerenStr.toLong()
                    )

                    if (response.isSuccessful) {
                        Toast.makeText(this@AdaugareMeciActivity, "Meci adăugat cu succes!", Toast.LENGTH_SHORT).show()
                        finish() // Închidem fereastra și ne întoarcem la listă
                    } else {
                        // 3. Afișăm eroarea exactă de la server (ex: "Conflict de oră")
                        val eroareServer = response.errorBody()?.string() ?: "Eroare necunoscută"
                        Toast.makeText(this@AdaugareMeciActivity, eroareServer, Toast.LENGTH_LONG).show()
                        // NOTĂ: Datele rămân în EditText-uri, nu am dat "clear", deci userul poate modifica
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@AdaugareMeciActivity, "Eroare: Verificați formatul datelor (Data: YYYY-MM-DD)", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}