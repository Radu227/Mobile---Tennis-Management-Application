package com.example.aplicatie_tenis

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DashboardJucatorActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_jucator)

        //Preluam datele trimise prin login
        val userId = intent.getLongExtra("USER_ID", -1)
        val userName = intent.getStringExtra("USER_NAME") ?: "Jucător"
        val userPoints = intent.getIntExtra("USER_POINTS", 0)

        //Le afisam in textul de sus
        findViewById<TextView>(R.id.txtWelcome).text = "Salut, $userName!"
        findViewById<TextView>(R.id.txtPoints).text = "Puncte ATP: $userPoints"

        //Legam butonul pentru profilul jucatorilor
        val btnViewProfiles = findViewById<Button>(R.id.btnViewProfiles)
        btnViewProfiles.setOnClickListener {
            val intentProfil = Intent(this, VizualizareProfilActivity::class.java)

            //Trimitem id-ul mai departe la ecranul de profiluri
            intentProfil.putExtra("MY_ID", userId)

            startActivity(intentProfil)
        }
    }
}