package com.tenis.wimbledon.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "meciuri")
public class Meci {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; //

    private String numeMeci; //
    private LocalDate data; //
    private LocalTime ora; //
    private int locuriDisponibile; //
    private int puncteATPminime; //

    // RELAȚIA CU TURNEUL
    @ManyToOne
    @JoinColumn(name = "turneu_id") // Aceasta va fi coloana din tabelul de meciuri
    private Turneu turneu;

    // RELAȚIA CU TERENUL
    @ManyToOne
    @JoinColumn(name = "teren_id")
    private Teren teren;

    @ManyToMany
    @JoinTable(
            name = "meciuri_arbitri", // Numele tabelului de legătură
            joinColumns = @JoinColumn(name = "meci_id"), // Cheia din acest tabel
            inverseJoinColumns = @JoinColumn(name = "arbitru_id") // Cheia din celălalt tabel
    )
    private List<Arbitru> arbitri = new ArrayList<>();

    public Meci() {}

    // Gettere și Settere pentru noile obiecte
    public Turneu getTurneu() { return turneu; }
    public void setTurneu(Turneu turneu) { this.turneu = turneu; }

    public Teren getTeren() { return teren; }
    public void setTeren(Teren teren) { this.teren = teren; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeMeci() { return numeMeci; }
    public void setNumeMeci(String numeMeci) { this.numeMeci = numeMeci; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public LocalTime getOra() { return ora; }
    public void setOra(LocalTime ora) { this.ora = ora; }

    public int getLocuriDisponibile() { return locuriDisponibile; }
    public void setLocuriDisponibile(int locuriDisponibile) { this.locuriDisponibile = locuriDisponibile; }

    public int getPuncteATPminime() { return puncteATPminime; }
    public void setPuncteATPminime(int puncteATPminime) { this.puncteATPminime = puncteATPminime; }

    public List<Arbitru> getArbitri() { return arbitri; }
    public void setArbitri(List<Arbitru> arbitri) { this.arbitri = arbitri; }

}