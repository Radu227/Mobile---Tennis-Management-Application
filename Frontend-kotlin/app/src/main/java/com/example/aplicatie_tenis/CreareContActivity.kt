package com.example.aplicatie_tenis

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aplicatie_tenis.model.Utilizator
import com.example.aplicatie_tenis.network.RetrofitClient
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class CreareContActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_creare_cont)

        //casutele text de pe ecran
        val etNume = findViewById<TextInputEditText>(R.id.txtRegLastName)
        val etPrenume = findViewById<TextInputEditText>(R.id.txtRegFirstName)
        val etUsername = findViewById<TextInputEditText>(R.id.txtRegUsername)
        val etParola = findViewById<TextInputEditText>(R.id.txtRegPassword)
        val etPuncteAtp = findViewById<TextInputEditText>(R.id.txtRegAtpPoints)
        val btnSubmit = findViewById<Button>(R.id.btnRegisterSubmit)

        //apasarea butonului creare cont
        btnSubmit.setOnClickListener {
            //citim datele din casetele text
            val nume = etNume.text.toString().trim()
            val prenume = etPrenume.text.toString().trim()
            val username = etUsername.text.toString().trim()
            val parola = etParola.text.toString().trim()
            val puncteString = etPuncteAtp.text.toString().trim()

            if (nume.isEmpty() || prenume.isEmpty() || username.isEmpty() || parola.isEmpty() || puncteString.isEmpty()) {
                Toast.makeText(this, "Te rog completează toate câmpurile!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            //Transforma punctele din text in numar
            val puncteAtp: Int
            try {
                puncteAtp = puncteString.toInt()
            } catch (e: Exception) {
                Toast.makeText(this, "Punctele ATP trebuie să fie un număr valid!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            //Cream utilizatorul pe care il trimitem spre server
            val jucatorNou = Utilizator(
                nume = nume,
                prenume = prenume,
                username = username,
                parola = parola,
                rol = "JUCATOR",
                puncteAtp = puncteAtp,
                pozaProfil = null
            )

            //Deschidem "tunelul" spre server si trimitem datele
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.instance.register(jucatorNou)

                    if (response.isSuccessful) {
                        Toast.makeText(this@CreareContActivity, "Cont creat cu succes!", Toast.LENGTH_LONG).show()
                        //Daca s-a creat contul, inchidem fereastra si mergem inapoi la login
                        finish()
                    } else {
                        Toast.makeText(this@CreareContActivity, "Eroare: Username-ul există deja sau date invalide.", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@CreareContActivity, "Eroare server. Verifică conexiunea.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}