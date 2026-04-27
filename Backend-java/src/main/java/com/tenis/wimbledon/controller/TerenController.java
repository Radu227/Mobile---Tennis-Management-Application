package com.tenis.wimbledon.controller;

import com.tenis.wimbledon.model.Teren;
import com.tenis.wimbledon.service.TerenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/terenuri")
public class TerenController {

    @Autowired
    private TerenService terenService;

    @GetMapping
    public List<Teren> getToateTerenurile() {
        return terenService.getToateTerenurile();
    }
}