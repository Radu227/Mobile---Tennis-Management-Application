package com.example.aplicatie_tenis

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aplicatie_tenis.model.Utilizator
import com.example.aplicatie_tenis.network.RetrofitClient
import kotlinx.coroutines.launch
import coil.load
import coil.transform.CircleCropTransformation
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import androidx.appcompat.app.AlertDialog
import android.content.Intent
import coil.request.CachePolicy

class VizualizareProfilActivity : AppCompatActivity() {
    private var listaJucatori: List<Utilizator> = listOf()
    private var myId: Long = -1

    //Definim selectorul de poze
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: android.net.Uri? ->
        uri?.let { selectedUri ->
            val imageView = findViewById<ImageView>(R.id.imgProfilePicture)

            //Afisam pe ecran imediat
            imageView.load(selectedUri) {
                transformations(CircleCropTransformation())
            }

            //trimite la server
            trimitePozaLaServer(selectedUri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vizualizare_profil)

        //Luam id-ul trimis prin internet
        myId = intent.getLongExtra("MY_ID", -1)

        val dropdown = findViewById<AutoCompleteTextView>(R.id.spinnerUsernames)
        val btnChangePhoto = findViewById<Button>(R.id.btnChangePhoto)
        val btnDeconectare = findViewById<Button>(R.id.btnDeconectare) // ADAUGAT

        //lansam descarcarea datelor din server
        incarcaJucatorii(dropdown)

        //Configuram ce se inatmpla cand selectam un jucator
        configurazaSelectia(dropdown, btnChangePhoto, btnDeconectare)

        btnChangePhoto.setOnClickListener {
            //Deschide galeria si ia doar imaginile
            pickImageLauncher.launch("image/*")
        }

        //Butonul de deconectare
        btnDeconectare.setOnClickListener {
            arataDialogDeconectare()
        }
    }

    private fun incarcaJucatorii(dropdown: AutoCompleteTextView) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.instance.getAllUtilizatori()
                if (response.isSuccessful && response.body() != null) {
                    listaJucatori = response.body()!!

                    println("DEBUG: Am primit ${listaJucatori.size} jucatori de la server!")

                    //Luam doar username-urile din lista de jucatori
                    val usernames = listaJucatori.map { it.username }

                    //Crearea adapterului pentru dropdown
                    val adapter = ArrayAdapter(
                        this@VizualizareProfilActivity,
                        android.R.layout.simple_list_item_1,
                        usernames
                    )
                    dropdown.setAdapter(adapter)
                    //Face dropdown-ul activ, fara sa tastez ceva
                    dropdown.setOnClickListener { dropdown.showDropDown() }
                } else {
                    Toast.makeText(this@VizualizareProfilActivity, "Serverul a răspuns cu eroare", Toast.LENGTH_SHORT).show()}
            } catch (e: Exception) {
                Toast.makeText(this@VizualizareProfilActivity, "Eroare la server!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun configurazaSelectia(dropdown: AutoCompleteTextView, btnPhoto: Button, btnDeconectare: Button) {
        dropdown.setOnItemClickListener { parent, _, position, _ ->
            val selectedUsername = parent.getItemAtPosition(position).toString()
            val jucator = listaJucatori.find { it.username == selectedUsername }

            jucator?.let {
                //Actualizam datele
                findViewById<TextView>(R.id.txtLastName).text = it.nume
                findViewById<TextView>(R.id.txtFirstName).text = it.prenume
                findViewById<TextView>(R.id.txtUsername).text = "@${it.username}"
                findViewById<TextView>(R.id.txtAtpPoints).text = it.puncteAtp.toString()

                val imageView = findViewById<ImageView>(R.id.imgProfilePicture)

                //Resetez imaginea de profil
                if (it.pozaProfil != null) {
                    val urlPoza = "http://192.168.1.130:8080/api/utilizatori/poza/${it.pozaProfil}"
                    imageView.load(urlPoza) {
                        placeholder(android.R.drawable.ic_menu_gallery)
                        error(android.R.drawable.ic_menu_report_image)
                        memoryCachePolicy(CachePolicy.DISABLED)
                        diskCachePolicy(CachePolicy.DISABLED)
                    }

                } else {
                    imageView.load(android.R.drawable.ic_menu_gallery) {
                        transformations(CircleCropTransformation())
                    }
                }

                //Verfiica daca e profilul userului logat
                if (it.id == myId) {
                    btnPhoto.visibility = View.VISIBLE
                    btnDeconectare.visibility = View.VISIBLE
                } else {
                    btnPhoto.visibility = View.GONE
                    btnDeconectare.visibility = View.GONE
                }
            }
        }
    }

    private fun trimitePozaLaServer(uri: android.net.Uri) {
        lifecycleScope.launch {
            try {
                val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@launch

                val requestFile = okhttp3.RequestBody.create("image/*".toMediaTypeOrNull(), bytes)

                val body = okhttp3.MultipartBody.Part.createFormData("foto", "${myId}_profil.jpg", requestFile)

                val response = RetrofitClient.instance.uploadPoza(myId, body)

                if (response.isSuccessful) {
                    Toast.makeText(this@VizualizareProfilActivity, "Succes! Poză salvată pe D:", Toast.LENGTH_SHORT).show()
                    //Reincarcam lista de jucatori pentru a actualiza imaginea de profil
                    incarcaJucatorii(findViewById(R.id.spinnerUsernames))
                } else {
                    //Vedem exact ce eroare am primit
                    Toast.makeText(this@VizualizareProfilActivity, "Server Error: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                android.util.Log.e("TENIS_APP", "Eroare la upload", e)
                Toast.makeText(this@VizualizareProfilActivity, "Eroare: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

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

    private fun efectueazaDeconectarea() {
        val intent = Intent(this, MainActivity::class.java)

        //Sterge tot istoricul de activitati
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}