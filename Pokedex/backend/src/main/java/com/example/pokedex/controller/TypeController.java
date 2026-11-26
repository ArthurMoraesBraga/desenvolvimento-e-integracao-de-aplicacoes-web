package com.example.pokedex.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.pokedex.model.PokemonType;
import com.example.pokedex.repository.PokemonTypeRepository;

@RestController
@RequestMapping("/api/types")
public class TypeController {

    private final PokemonTypeRepository repository;

    public TypeController(PokemonTypeRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<PokemonType> list() {
        return repository.findAll(Sort.by("id"));
    }
}
