package com.tenis.wimbledon.repository;

import com.tenis.wimbledon.model.Teren;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TerenRepository extends JpaRepository<Teren, Long> {
}