package com.example.aplicatie_tenis

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aplicatie_tenis.network.RetrofitClient
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etUsername = findViewById<TextInputEditText>(R.id.txtLoginUsername)
        val etParola = findViewById<TextInputEditText>(R.id.txtLoginPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGoToRegister = findViewById<Button>(R.id.btnGoToRegister)

        btnLogin.setOnClickListener {
            val usernameIntrodus = etUsername.text.toString().trim()
            val parolaIntrodusa = etParola.text.toString().trim()

            if (usernameIntrodus.isEmpty() || parolaIntrodusa.isEmpty()) {
                //Mesajul de eroare
                Toast.makeText(this, "Te rog completează ambele câmpuri!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener //Daca nu e valid, orpim aici
            }

            //Deschidem tunelul spre internet
            lifecycleScope.launch {
                try {
                    //Trimite datele la server
                    val response = RetrofitClient.instance.login(usernameIntrodus, parolaIntrodusa)

                    //Verifica raspunsul de la server
                    if (response.isSuccessful && response.body() != null) {
                        val utilizatorLogat = response.body()!!

                        //Verificăm rolul primit de la baza de date
                        if (utilizatorLogat.rol != null && utilizatorLogat.rol.uppercase() == "MANAGER") {

                            //Calea pentru MANAGER
                            val intent = android.content.Intent(this@MainActivity, DashboardManagerActivity::class.java)
                            intent.putExtra("USER_ID", utilizatorLogat.id)
                            intent.putExtra("USER_NAME", utilizatorLogat.nume)

                            startActivity(intent)
                            finish() //Închidem login-ul

                        } else {

                            //Calea pentru JUCĂTOR
                            val intent = android.content.Intent(this@MainActivity, DashboardJucatorActivity::class.java)
                            intent.putExtra("USER_ID", utilizatorLogat.id)
                            intent.putExtra("USER_NAME", utilizatorLogat.nume)
                            intent.putExtra("USER_POINTS", utilizatorLogat.puncteAtp)

                            startActivity(intent)
                            finish() //Închidem login-ul
                        }
                    } else {
                        //Daca serverul a trimis eroare
                        Toast.makeText(this@MainActivity, "Username sau parolă greșită!", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    //Daca este vreo problema de la server(java)
                    Toast.makeText(this@MainActivity, "Eroare server: Ceva nu a mers bine.", Toast.LENGTH_LONG).show()
                }
            }
        }

        //Deschidem ecranul de creare cont
        btnGoToRegister.setOnClickListener {
            val intent = android.content.Intent(this, CreareContActivity::class.java)
            startActivity(intent)
        }
    }
}