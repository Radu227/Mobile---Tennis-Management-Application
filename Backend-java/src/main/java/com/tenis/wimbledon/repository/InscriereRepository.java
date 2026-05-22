package com.tenis.wimbledon.repository;

import com.tenis.wimbledon.model.Inscriere;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InscriereRepository extends JpaRepository<Inscriere, Long> {

    // Aducem toate inscrierile unui anumit jucator (pentru ecranul "Inscrierile Mele")
    List<Inscriere> findByJucatorId(Long jucatorId);

    // Aducem inscrierile dupa status
    List<Inscriere> findByStatus(String status);

    // Verificam daca un jucator este deja inscris la un meci ca sa nu se inscrie de doua ori
    boolean existsByJucatorIdAndMeciId(Long jucatorId, Long meciId);
}