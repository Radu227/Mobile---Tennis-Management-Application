package com.tenis.wimbledon.controller;

import com.tenis.wimbledon.model.Inscriere;
import com.tenis.wimbledon.service.InscriereService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inscrieri")
public class InscriereController {

    @Autowired
    private InscriereService inscriereService;

    // Jucatorul se inscrie (Primeste id-urile prin URL: /api/inscrieri/solicita?jucatorId=1&meciId=2)
    @PostMapping("/solicita")
    public ResponseEntity<?> solicitaInscriere(@RequestParam Long jucatorId, @RequestParam Long meciId) {
        try {
            Inscriere inscriereNoua = inscriereService.solicitaInscriere(jucatorId, meciId);
            return ResponseEntity.ok(inscriereNoua);
        } catch (Exception e) {
            // Daca are puncte ATP prea putine, ii trimitem direct mesajul de eroare ca text
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Jucatorul cere sa-si vada propriile cereri
    @GetMapping("/jucator/{id}")
    public ResponseEntity<List<Inscriere>> getInscrieriJucator(@PathVariable Long id) {
        return ResponseEntity.ok(inscriereService.getInscrieriPentruJucator(id));
    }

    //Managerul cere sa vada absolut toate cererile
    @GetMapping("/toate")
    public ResponseEntity<List<Inscriere>> getToateInscrierile() {
        return ResponseEntity.ok(inscriereService.getToateInscrierile());
    }

    //Managerul modifica statusul cererii prin buton
    @PutMapping("/{id}/status")
    public ResponseEntity<?> schimbaStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            return ResponseEntity.ok(inscriereService.schimbaStatus(id, status));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}