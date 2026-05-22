package com.tenis.wimbledon.controller;

import com.tenis.wimbledon.model.Meci;
import com.tenis.wimbledon.service.MeciService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meciuri")
public class MeciController {

    @Autowired
    private MeciService meciService;

    // UC-9: Vizualizare toate meciurile
    @GetMapping
    public ResponseEntity<List<Meci>> getToateMeciurile() {
        // Cerem meciurile de la service
        List<Meci> listaMeciuri = meciService.getToateMeciurile();

        // Le punem pe tavă (ResponseEntity) și dăm statusul 200 OK
        return ResponseEntity.ok(listaMeciuri);
    }

    @PostMapping("/adauga")
    public ResponseEntity<?> adaugaMeci(@RequestBody Meci meci,
                                        @RequestParam Long idTurneu,
                                        @RequestParam Long idTeren) {
        try {
            Meci meciSalvat = meciService.adaugaMeci(meci, idTurneu, idTeren);
            return ResponseEntity.ok(meciSalvat);
        } catch (Exception e) {
            //Trimitem mesajul de eroare (ex: "Terenul nu există") către Android
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/sterge/{id}")
    public ResponseEntity<?> stergeMeci(@PathVariable Long id) {
        try {
            meciService.stergeMeci(id);
            return ResponseEntity.ok("Meciul cu ID-ul " + id + " a fost șters.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/modifica/{id}")
    public ResponseEntity<?> modifica(@PathVariable Long id, @RequestBody Meci meci,
                                      @RequestParam Long idTurneu, @RequestParam Long idTeren) {
        try {
            return ResponseEntity.ok(meciService.modificaMeci(id, meci, idTurneu, idTeren));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/asociaza-arbitri")
    public ResponseEntity<?> asociazaArbitri(@PathVariable Long id, @RequestBody List<Long> idUriArbitri) {
        try {
            meciService.asociazaArbitriLaMeci(id, idUriArbitri);
            return ResponseEntity.ok("Arbitrii au fost asociați cu succes!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Eroare la asociere: " + e.getMessage());
        }
    }
}