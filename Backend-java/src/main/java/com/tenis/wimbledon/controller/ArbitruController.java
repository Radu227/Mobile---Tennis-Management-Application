package com.tenis.wimbledon.controller;

import com.tenis.wimbledon.model.Arbitru;
import com.tenis.wimbledon.repository.ArbitruRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/arbitri")
public class ArbitruController {

    @Autowired
    private ArbitruRepository arbitruRepository;

    @GetMapping
    public ResponseEntity<List<Arbitru>> getTotiArbitrii() {
        return ResponseEntity.ok(arbitruRepository.findAll());
    }
}