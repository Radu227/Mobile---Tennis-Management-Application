package com.tenis.wimbledon.controller;

import com.tenis.wimbledon.model.Jucator;
import com.tenis.wimbledon.model.Utilizator;
import com.tenis.wimbledon.service.UtilizatorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

@RestController
@RequestMapping("/api/utilizatori") //Toate link-urile vor incepe cu asta
public class UtilizatorController {

    @Autowired
    private UtilizatorService utilizatorService;

    //Endpoint pentru logare
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String username, @RequestParam String parola) {
        Optional<Utilizator> utilizator = utilizatorService.login(username, parola);

        if (utilizator.isPresent()) {
            //Trimitem obiectul utilizator
            return ResponseEntity.ok(utilizator.get());
        } else {
            //Trimitem eroare
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Username sau parolă greșită!");
        }
    }

    //Endpoint pentru inregistrare jucator
    //Android-ul va trimite un obiect JSON in corpul cererii
    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody Jucator jucator) {
        String rezultat = utilizatorService.inregistrareJucator(jucator);

        if (rezultat.contains("Succes")) {
            return ResponseEntity.ok(rezultat);
        } else {
            return ResponseEntity.badRequest().body(rezultat);
        }
    }

    @GetMapping("/profil/{username}")
    public ResponseEntity<?> getProfil(@PathVariable String username) {
        Optional<Utilizator> utilizator = utilizatorService.gasesteDupaUsername(username);

        if (utilizator.isPresent()) {
            return ResponseEntity.ok(utilizator.get());
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Profilul nu a fost găsit!");
        }
    }

    @GetMapping("/jucatori")
    public ResponseEntity<?> getTotiJucatorii() {
        return ResponseEntity.ok(utilizatorService.getTotiJucatorii());
    }

    @GetMapping("/poza/{numeFisier}")
    public ResponseEntity<Resource> getPoza(@PathVariable String numeFisier) throws MalformedURLException {
        Path cale = Paths.get("D:/RADU/ISS/wimbledon/poze/" + numeFisier);
        Resource resursa = new UrlResource(cale.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(resursa);
    }

    //Metoda care primeste poza de la android
    @PostMapping("/{id}/upload-poza")
    public ResponseEntity<?> uploadPoza(@PathVariable Long id, @RequestParam("foto") MultipartFile fisier) {
        try {
            Optional<Utilizator> uOpt = utilizatorService.gasesteDupaId(id);
            if (uOpt.isEmpty()) return ResponseEntity.status(404).body("Utilizator negăsit");

            Utilizator u = uOpt.get();

            //Verifica daca e jucator
            if (u instanceof Jucator) {
                //Facem cast ca sa avem acces la metoda
                Jucator j = (Jucator) u;

                String numeFisier = utilizatorService.salveazaPozaPeDisc(id, fisier);

                j.setPozaProfil(numeFisier);
                utilizatorService.salveazaUtilizator(j);

                return ResponseEntity.ok().body("{\"status\": \"Succes\", \"fisier\": \"" + numeFisier + "\"}");
            } else {
                return ResponseEntity.badRequest().body("Doar jucătorii pot avea poză de profil!");
            }
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Eroare la server: " + e.getMessage());
        }
    }
}