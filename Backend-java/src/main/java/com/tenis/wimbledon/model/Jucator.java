package com.tenis.wimbledon.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("JUCATOR")
public class Jucator extends Utilizator {

    @Column(name = "puncte_atp")
    private Integer puncteAtp;

    @Column(name = "poza_profil")
    private String pozaProfil;

    public Jucator() {
    }

    // Constructorul complet
    public Jucator(String nume, String prenume, String username, String parola, Integer puncteAtp, String pozaProfil) {
        super(nume, prenume, username, parola);
        this.puncteAtp = puncteAtp;
        this.pozaProfil = pozaProfil;
    }

    public Integer getPuncteAtp() {
        return puncteAtp;
    }

    public void setPuncteAtp(Integer puncteAtp) {
        this.puncteAtp = puncteAtp;
    }

    public String getPozaProfil() {
        return pozaProfil;
    }
    public void setPozaProfil(String pozaProfil) {
        this.pozaProfil = pozaProfil;
    }
}