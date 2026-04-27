package com.tenis.wimbledon.model;

import jakarta.persistence.*;

@Entity
@Table(name = "turnee")
public class Turneu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //

    private String nume; //
    private double buget; //

    public Turneu() {}

    // Gettere și Settere
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNume() { return nume; }
    public void setNume(String nume) { this.nume = nume; }
    public double getBuget() { return buget; }
    public void setBuget(double buget) { this.buget = buget; }
}