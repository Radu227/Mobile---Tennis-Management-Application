package com.example.aplicatie_tenis

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class DashboardManagerActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Aici îi spunem să afișeze design-ul din activity_dashboard_manager.xml
        setContentView(R.layout.activity_dashboard_manager)

        //Căutăm butonul în design-ul XML folosind ID-ul lui
        val btnMeciuri = findViewById<Button>(R.id.btnManageMatches)

        //Îi spunem butonului ce să facă atunci când este apăsat
        btnMeciuri.setOnClickListener {
            //Creăm intenția de a merge către noul ecran
            val intent = Intent(this, GestionareMeciuriManagerActivity::class.java)

            //Pornim ecranul
            startActivity(intent)
        }
    }
}