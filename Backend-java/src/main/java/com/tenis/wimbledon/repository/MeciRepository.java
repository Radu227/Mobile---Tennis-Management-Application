package com.tenis.wimbledon.repository;

import com.tenis.wimbledon.model.Meci;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

@Repository
public interface MeciRepository extends JpaRepository<Meci, Long> {
    Optional<Meci> findByDataAndOraAndTerenId(LocalDate data, LocalTime ora, Long terenId);
}