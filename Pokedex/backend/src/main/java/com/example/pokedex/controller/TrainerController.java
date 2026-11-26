package com.example.pokedex.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.Trainer;
import com.example.pokedex.service.TrainerService;

@RestController
@RequestMapping("/api/trainers")
public class TrainerController {

    private final TrainerService service;

    public TrainerController(TrainerService service) {
        this.service = service;
    }

    @GetMapping
    public List<Trainer> list() {
        return service.list();
    }

    @GetMapping("/{id}/pokemons")
    public List<Pokemon> team(@PathVariable Integer id) {
        return service.team(id);
    }
}
