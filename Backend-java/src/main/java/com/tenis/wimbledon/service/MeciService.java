package com.tenis.wimbledon.service;

import com.tenis.wimbledon.model.Arbitru;
import com.tenis.wimbledon.model.Meci;
import com.tenis.wimbledon.model.Teren;
import com.tenis.wimbledon.model.Turneu;
import com.tenis.wimbledon.repository.ArbitruRepository;
import com.tenis.wimbledon.repository.MeciRepository;
import com.tenis.wimbledon.repository.TerenRepository;
import com.tenis.wimbledon.repository.TurneuRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MeciService {

    @Autowired
    private MeciRepository meciRepository;
    @Autowired
    private TurneuRepository turneuRepository;
    @Autowired
    private TerenRepository terenRepository;

    // Metodă esențială pentru UC-9 (Vizualizare Meciuri)
    // Returnează o listă completă cu toate meciurile din baza de date
    public List<Meci> getToateMeciurile() {
        return meciRepository.findAll(); // Metoda findAll() e generată automat de Spring Boot
    }

    public Meci adaugaMeci(Meci meci, Long idTurneu, Long idTeren) throws Exception {
        // 1. Verificare existență Turneu
        Turneu turneu = turneuRepository.findById(idTurneu)
                .orElseThrow(() -> new Exception("Eroare: Turneul cu ID-ul " + idTurneu + " nu există!"));

        // 2. Verificare existență Teren
        Teren teren = terenRepository.findById(idTeren)
                .orElseThrow(() -> new Exception("Eroare: Terenul cu ID-ul " + idTeren + " nu există!"));

        // 3. Verificare conflict de programare (Data, Ora, Teren)
        if (meciRepository.findByDataAndOraAndTerenId(meci.getData(), meci.getOra(), idTeren).isPresent()) {
            throw new Exception("Eroare: Există deja un meci programat pe acest teren la această oră!");
        }

        // 4. Setăm obiectele reale în meci
        meci.setTurneu(turneu);
        meci.setTeren(teren);

        meci.setId(null);

        return meciRepository.save(meci);
    }

    public void stergeMeci(Long id) throws Exception {
        if (!meciRepository.existsById(id)) {
            throw new Exception("Eroare: Meciul nu a fost găsit în baza de date!");
        }
        meciRepository.deleteById(id);
    }

    public Meci modificaMeci(Long id, Meci dateNoi, Long idTurneu, Long idTeren) throws Exception {
        Meci meciExistent = meciRepository.findById(id)
                .orElseThrow(() -> new Exception("Meciul nu există!"));

        // Actualizăm datele
        meciExistent.setNumeMeci(dateNoi.getNumeMeci());
        meciExistent.setData(dateNoi.getData());
        meciExistent.setOra(dateNoi.getOra());
        meciExistent.setLocuriDisponibile(dateNoi.getLocuriDisponibile());
        meciExistent.setPuncteATPminime(dateNoi.getPuncteATPminime());

        // Re-validăm turneul și terenul (ca la adăugare)
        meciExistent.setTurneu(turneuRepository.findById(idTurneu).get());
        meciExistent.setTeren(terenRepository.findById(idTeren).get());

        return meciRepository.save(meciExistent);
    }

    @Autowired
    private ArbitruRepository arbitruRepository;

    public void asociazaArbitriLaMeci(Long idMeci, List<Long> idUriArbitri) throws Exception {
        //Cauta meciul
        Meci meci = meciRepository.findById(idMeci)
                .orElseThrow(() -> new Exception("Meciul cu ID " + idMeci + " nu există!"));

        List<Arbitru> arbitriGasiti = arbitruRepository.findAllById(idUriArbitri);

        meci.setArbitri(arbitriGasiti);

        meciRepository.save(meci);
    }
}