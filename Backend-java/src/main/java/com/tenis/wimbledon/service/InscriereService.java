package com.tenis.wimbledon.service;

import com.tenis.wimbledon.model.Inscriere;
import com.tenis.wimbledon.model.Jucator;
import com.tenis.wimbledon.model.Meci;
import com.tenis.wimbledon.model.Utilizator;
import com.tenis.wimbledon.repository.InscriereRepository;
import com.tenis.wimbledon.repository.MeciRepository;
import com.tenis.wimbledon.repository.UtilizatorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class InscriereService {

    @Autowired
    private InscriereRepository inscriereRepository;

    @Autowired
    private UtilizatorRepository utilizatorRepository;

    @Autowired
    private MeciRepository meciRepository;

    //Metoda prin care un jucator solicita inscrierea
    public Inscriere solicitaInscriere(Long jucatorId, Long meciId) throws Exception {

        //Cautam utilizatorul in baza de date
        Utilizator utilizatorGasit = utilizatorRepository.findById(jucatorId)
                .orElseThrow(() -> new Exception("Utilizatorul nu a fost gasit"));

        //Ne asiguram ca utilizatorul gasit este chiar un Jucator, nu un Manager
        if (!(utilizatorGasit instanceof Jucator)) {
            throw new Exception("Doar jucatorii se pot inscrie la meciuri!");
        }

        //Transformam (Casting) Utilizatorul in Jucator ca sa avem acces la punctele ATP
        Jucator jucator = (Jucator) utilizatorGasit;

        //Cautam meciul
        Meci meci = meciRepository.findById(meciId)
                .orElseThrow(() -> new Exception("Meciul nu a fost gasit"));

        //Verificam sa nu se fi inscris deja (ca sa nu faca spam pe buton)
        if (inscriereRepository.existsByJucatorIdAndMeciId(jucatorId, meciId)) {
            throw new Exception("Esti deja inscris la acest meci!");
        }

        //Regula de validare
        if (jucator.getPuncteAtp() < meci.getPuncteATPminime()) {
            throw new Exception("Nu ai suficiente puncte ATP pentru a juca in acest meci!");
        }

        //Construim "dosarul" de inscriere
        Inscriere inscriere = new Inscriere();
        inscriere.setJucator(jucator);
        inscriere.setMeci(meci);
        inscriere.setStatus("IN_ASTEPTARE");
        inscriere.setDataCrearii(LocalDateTime.now()); // Aici "pornim" ceasul

        return inscriereRepository.save(inscriere);
    }

    //Returnam doar inscrierile unui anumit jucator
    public List<Inscriere> getInscrieriPentruJucator(Long jucatorId) {
        return inscriereRepository.findByJucatorId(jucatorId);
    }

    //Returnam toate inscrierile pentru ca managerul sa le vada
    public List<Inscriere> getToateInscrierile() {
        return inscriereRepository.findAll();
    }

    //Metoda pentru cand managerul apasa pe butonul "Accepta" sau "Respinge"
    public Inscriere schimbaStatus(Long id, String noulStatus) {
        Inscriere inscriere = inscriereRepository.findById(id).orElseThrow();

        // Verificam daca managerul vrea sa accepte cererea
        if ("ACCEPTAT".equalsIgnoreCase(noulStatus)) {

            // 1. Blocada de timp: verificam daca s-a intarziat mai mult de 30 de secunde
            long secunde = java.time.Duration.between(inscriere.getDataCrearii(), java.time.LocalDateTime.now()).getSeconds();
            if (secunde > 30) {
                inscriere.setStatus("RESPINS"); // Il fortam pe respins
                return inscriereRepository.save(inscriere);
            }

            // 2. Blocada de locuri: scadem locul doar daca cererea nu era deja aprobata anterior
            if (!"ACCEPTAT".equalsIgnoreCase(inscriere.getStatus())) {
                Meci meci = inscriere.getMeci();

                if (meci.getLocuriDisponibile() > 0) {
                    // Mai sunt locuri: scadem un loc si salvam meciul
                    meci.setLocuriDisponibile(meci.getLocuriDisponibile() - 1);
                    meciRepository.save(meci);
                } else {
                    // Nu mai sunt locuri: fortam statusul pe RESPINS direct
                    inscriere.setStatus("RESPINS");
                    return inscriereRepository.save(inscriere);
                }
            }
        }

        inscriere.setStatus(noulStatus);
        return inscriereRepository.save(inscriere);
    }

    //CRONOMETRUL AUTOMAT (Auto-respingere)
    //Aceasta adnotare face ca metoda sa ruleze singura, in fundal, o data la 1000 milisecunde (1 secunda)
    @Scheduled(fixedRate = 1000)
    public void curataCererileExpirate() {
        //Cautam doar cererile pe care managerul nu le-a atins inca
        List<Inscriere> cereri = inscriereRepository.findByStatus("IN_ASTEPTARE");
        LocalDateTime acum = LocalDateTime.now();

        for (Inscriere cerere : cereri) {
            //Calculam cate secunde au trecut de cand a apasat jucatorul butonul
            long secundeTrecute = ChronoUnit.SECONDS.between(cerere.getDataCrearii(), acum);

            //Daca a stat mai mult de 30 de secunde pe "IN_ASTEPTARE", o ucidem.
            if (secundeTrecute >= 30) {
                cerere.setStatus("RESPINS");
                inscriereRepository.save(cerere);
            }
        }
    }
}