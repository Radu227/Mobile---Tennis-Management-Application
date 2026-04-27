package com.tenis.wimbledon.service;

import com.tenis.wimbledon.model.Teren;
import com.tenis.wimbledon.repository.TerenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TerenService {
    @Autowired
    private TerenRepository terenRepository;

    public List<Teren> getToateTerenurile() {
        return terenRepository.findAll();
    }
}