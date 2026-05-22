package com.example.aplicatie_tenis

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AlertDialog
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

        // LOGICA NOUA PENTRU GESTIONARE INSCRIERI
        val btnInscrieri = findViewById<Button>(R.id.btnManageEntries)

        btnInscrieri.setOnClickListener {
            // Cream intentia de a merge catre noul ecran al managerului
            val intentInscrieri = Intent(this, InscrieriManagerActivity::class.java)
            startActivity(intentInscrieri)
        }

        val btnDeconectare = findViewById<Button>(R.id.btnDeconectareManager)

        btnDeconectare.setOnClickListener {
            arataDialogDeconectare()
        }
    }

    // Funcție preluată din profil pentru a cere confirmarea
    private fun arataDialogDeconectare() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Deconectare")
        builder.setMessage("Ești sigur(ă) că vrei să te deconectezi?")

        builder.setPositiveButton("Da") { dialog, _ ->
            efectueazaDeconectarea()
        }

        builder.setNegativeButton("Nu") { dialog, _ ->
            dialog.dismiss()
        }

        builder.show()
    }

    // Funcția care închide sesiunea și trimite la pagina principală
    private fun efectueazaDeconectarea() {
        val intent = Intent(this, MainActivity::class.java)

        // Șterge tot istoricul de activități (ca să nu mai poată da "Back" managerul)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}