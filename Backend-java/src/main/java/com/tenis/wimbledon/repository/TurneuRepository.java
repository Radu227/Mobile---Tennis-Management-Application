package com.tenis.wimbledon.repository;

import com.tenis.wimbledon.model.Turneu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TurneuRepository extends JpaRepository<Turneu, Long> {
    Optional<Turneu> findByNumeIgnoreCase(String nume);
}