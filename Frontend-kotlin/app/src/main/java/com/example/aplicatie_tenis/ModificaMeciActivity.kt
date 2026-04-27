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

class ModificaMeciActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_modifica_meci)

        val etNume = findViewById<EditText>(R.id.etNumeMeci)
        val etData = findViewById<EditText>(R.id.etDataMeci)
        val etOra = findViewById<EditText>(R.id.etOraMeci)
        val etLocuri = findViewById<EditText>(R.id.etLocuri)
        val etPuncte = findViewById<EditText>(R.id.etPuncte)
        val etIdTurneu = findViewById<EditText>(R.id.etIdTurneu)
        val etIdTeren = findViewById<EditText>(R.id.etIdTeren)
        val btnModifica = findViewById<Button>(R.id.btnSalveazaMeci) // Pune ID-ul butonului tău de modificare

        // 1. Preluăm datele venite din Intent și completăm câmpurile
        val idMeci = intent.getLongExtra("ID_MECI", -1)

        etNume.setText(intent.getStringExtra("NUME"))
        etData.setText(intent.getStringExtra("DATA"))
        etOra.setText(intent.getStringExtra("ORA"))
        etLocuri.setText(intent.getIntExtra("LOCURI", 0).toString())
        etPuncte.setText(intent.getIntExtra("PUNCTE", 0).toString())
        etIdTurneu.setText(intent.getLongExtra("ID_TURNEU", 0).toString())
        etIdTeren.setText(intent.getLongExtra("ID_TEREN", 0).toString())

        // 2. Logica de pe butonul "Modifică"
        btnModifica.setOnClickListener {
            val nume = etNume.text.toString().trim()
            val dataStr = etData.text.toString().trim()
            val oraStr = etOra.text.toString().trim()
            val locuriStr = etLocuri.text.toString().trim()
            val puncteStr = etPuncte.text.toString().trim()
            val idTurneuStr = etIdTurneu.text.toString().trim()
            val idTerenStr = etIdTeren.text.toString().trim()

            // Validare rapidă
            if (nume.isEmpty() || dataStr.isEmpty() || oraStr.isEmpty() || idTurneuStr.isEmpty() || idTerenStr.isEmpty()) {
                Toast.makeText(this, "Toate câmpurile sunt obligatorii!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {
                    // Creăm obiectul meci cu datele noi din formular
                    val meciModificat = Meci(idMeci, nume, dataStr, oraStr, locuriStr.toInt(), puncteStr.toInt(),
                        Turneu(0, "", 0.0), Teren(0, "", "", 0))

                    // Trimitem cererea PUT către server
                    val response = RetrofitClient.instance.modificaMeci(
                        idMeci,
                        meciModificat,
                        idTurneuStr.toLong(),
                        idTerenStr.toLong()
                    )

                    if (response.isSuccessful) {
                        Toast.makeText(this@ModificaMeciActivity, "Meci modificat cu succes!", Toast.LENGTH_SHORT).show()
                        finish() // Închidem fereastra și ne întoarcem la listă
                    } else {
                        val eroareServer = response.errorBody()?.string() ?: "Eroare necunoscută"
                        Toast.makeText(this@ModificaMeciActivity, eroareServer, Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@ModificaMeciActivity, "Eroare rețea sau format invalid", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}