package com.tenis.wimbledon.model;

import jakarta.persistence.*;

@Entity
@Table(name = "arbitri")
public class Arbitru {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nume;
    private int aniExperienta;

    public Arbitru() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }

    public int getAniExperienta() { return aniExperienta; }
    public void setAniExperienta(int aniExperienta) { this.aniExperienta = aniExperienta; }
}