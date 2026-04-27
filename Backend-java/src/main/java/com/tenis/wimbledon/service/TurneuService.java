package com.tenis.wimbledon.service;

import com.tenis.wimbledon.model.Turneu;
import com.tenis.wimbledon.repository.TurneuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TurneuService {

    @Autowired
    private TurneuRepository turneuRepository;

    public Turneu adaugaTurneu(Turneu turneu) throws Exception {
        // Validare: Să nu existe deja un turneu cu același nume
        if (turneuRepository.findByNumeIgnoreCase(turneu.getNume()).isPresent()) {
            throw new Exception("Eroare: Un turneu cu numele '" + turneu.getNume() + "' există deja!");
        }

        // Fixul magic: îi spunem bazei de date că e un rând nou, ca să nu facă UPDATE
        turneu.setId(null);

        return turneuRepository.save(turneu);
    }

    public List<Turneu> getToateTurneele() {
        return turneuRepository.findAll();
    }
}