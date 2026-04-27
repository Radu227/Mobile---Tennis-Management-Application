package com.tenis.wimbledon.controller;

import com.tenis.wimbledon.model.Turneu;
import com.tenis.wimbledon.service.TurneuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/turnee")
public class TurneuController {

    @Autowired
    private TurneuService turneuService;

    @PostMapping("/adauga")
    public ResponseEntity<?> adaugaTurneu(@RequestBody Turneu turneu) {
        try {
            Turneu turneuSalvat = turneuService.adaugaTurneu(turneu);
            return ResponseEntity.ok(turneuSalvat);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public List<Turneu> getToateTurneele() {
        return turneuService.getToateTurneele();
    }
}