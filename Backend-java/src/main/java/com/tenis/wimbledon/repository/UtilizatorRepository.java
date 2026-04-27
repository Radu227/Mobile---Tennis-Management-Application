package com.tenis.wimbledon.repository;

import com.tenis.wimbledon.model.Utilizator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilizatorRepository extends JpaRepository<Utilizator, Long> {

    //Pentru logare
    Optional<Utilizator> findByUsername(String username);

    //Pentru creare cont
    boolean existsByUsername(String username);

    //Va cauta automat userii care au Jucator ca si rol
    List<Utilizator> findAllByRol(String rol);
}