package com.tenis.wimbledon.service;

import com.tenis.wimbledon.model.Jucator;
import com.tenis.wimbledon.model.Utilizator;
import com.tenis.wimbledon.repository.UtilizatorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;

@Service
public class UtilizatorService {

    @Autowired
    private UtilizatorRepository utilizatorRepository;

    public String inregistrareJucator(Jucator jucator) {
        //Verficam daca username-ul exista deja
        if (utilizatorRepository.existsByUsername(jucator.getUsername())) {
            return "Eroare: Username-ul este deja folosit!";
        }

        utilizatorRepository.save(jucator);
        return "Succes: Contul a fost creat!";
    }

    public Optional<Utilizator> login(String username, String parola) {
        Optional<Utilizator> utilizatorOpt = utilizatorRepository.findByUsername(username);

        if (utilizatorOpt.isPresent()) {
            Utilizator u = utilizatorOpt.get();

            if (u.getParola().equals(parola)) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }

    public Optional<Utilizator> gasesteDupaUsername(String username) {
        return utilizatorRepository.findByUsername(username);
    }

    public List<Utilizator> getTotiJucatorii() {
        return utilizatorRepository.findAllByRol("JUCATOR");
    }

    private final String UPLOAD_DIR = "D:/RADU/ISS/wimbledon/poze/"; //Folderul unde se salveaza pozele

    public String salveazaPozaPeDisc(Long id, MultipartFile fisier) throws IOException {
        File director = new File(UPLOAD_DIR);
        if (!director.exists()) {
            director.mkdirs();
        }

        //Extragem extensia originala
        String extensie = fisier.getOriginalFilename().substring(fisier.getOriginalFilename().lastIndexOf("."));
        String numeFisier = id + "_profil" + extensie;

        //Calea completa
        Path cale = Paths.get(UPLOAD_DIR + numeFisier);

        //Salvam fisierul
        Files.copy(fisier.getInputStream(), cale, StandardCopyOption.REPLACE_EXISTING);

        return numeFisier;
    }

    public Optional<Utilizator> gasesteDupaId(Long id) {
        return utilizatorRepository.findById(id);
    }

    public void salveazaUtilizator(Utilizator u) {
        utilizatorRepository.save(u);
    }




}