package com.tenis.wimbledon.model;

import jakarta.persistence.*;

@Entity
@Table(name = "terenuri")
public class Teren {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //

    private String nume; //
    private String locatie; //
    private int numarLocuri; //

    public Teren() {}

    // Gettere și Settere
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }
    public String getLocatie() { return locatie; }
    public void setLocatie(String locatie) { this.locatie = locatie; }
    public int getNumarLocuri() { return numarLocuri; }
    public void setNumarLocuri(int numarLocuri) { this.numarLocuri = numarLocuri; }
}