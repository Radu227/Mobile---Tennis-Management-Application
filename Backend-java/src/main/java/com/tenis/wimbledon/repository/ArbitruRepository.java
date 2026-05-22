package com.tenis.wimbledon.repository;

import com.tenis.wimbledon.model.Arbitru;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ArbitruRepository extends JpaRepository<Arbitru, Long> {
}