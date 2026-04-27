package com.tenis.wimbledon.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("MANAGER") // Aceasta e legătura cu cuvântul din baza de date
public class Manager extends Utilizator {

    // Folosim Integer (obiect) în loc de int (primitiv) ca să permită valoarea null
    private Integer aniExperienta;
    private Integer salariu;

    // Constructor gol (obligatoriu pentru Spring Boot/Hibernate)
    public Manager() {
        super();
    }

    // Constructor cu toți parametrii
    public Manager(String nume, String prenume, String username, String parola, Integer aniExperienta, Integer salariu) {
        // Trimitem datele de bază către clasa părinte (Utilizator)
        super(nume, prenume, username, parola);
        this.aniExperienta = aniExperienta;
        this.salariu = salariu;
    }

    // Gettere și Settere
    public Integer getAniExperienta() {
        return aniExperienta;
    }

    public void setAniExperienta(Integer aniExperienta) {
        this.aniExperienta = aniExperienta;
    }

    public Integer getSalariu() {
        return salariu;
    }

    public void setSalariu(Integer salariu) {
        this.salariu = salariu;
    }
}