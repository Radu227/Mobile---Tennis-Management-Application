package com.tenis.wimbledon.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inscrieri")
public class Inscriere {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Legatura cu jucatorul care se inscrie
    @ManyToOne
    @JoinColumn(name = "jucator_id")
    private Jucator jucator;

    // Legatura cu meciul la care se inscrie
    @ManyToOne
    @JoinColumn(name = "meci_id")
    private Meci meci;

    // Statusul cererii: IN_ASTEPTARE, ACCEPTAT, RESPINS
    private String status;

    // Aici salvam momentul exact in care a dat click pe buton, ca sa calculam cele 30 de secunde
    @Column(name = "data_crearii")
    private LocalDateTime dataCrearii;

    @jakarta.persistence.Transient
    private long secundeTrecute;

    public Inscriere() {
    }

    // Getters si Setters

    public long getSecundeTrecute() {
        if (this.dataCrearii != null) {
            return java.time.Duration.between(this.dataCrearii, java.time.LocalDateTime.now()).getSeconds();
        }
        return 0;
    }

    public void setSecundeTrecute(long secundeTrecute) {
        this.secundeTrecute = secundeTrecute;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Jucator getJucator() {
        return jucator;
    }

    public void setJucator(Jucator jucator) {
        this.jucator = jucator;
    }

    public Meci getMeci() {
        return meci;
    }

    public void setMeci(Meci meci) {
        this.meci = meci;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getDataCrearii() {
        return dataCrearii;
    }

    public void setDataCrearii(LocalDateTime dataCrearii) {
        this.dataCrearii = dataCrearii;
    }
}