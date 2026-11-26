package com.example.pokedex.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.example.pokedex.exception.ResourceNotFoundException;
import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.Trainer;
import com.example.pokedex.repository.PokemonRepository;
import com.example.pokedex.repository.TrainerRepository;

@Service
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final PokemonRepository pokemonRepository;

    public TrainerService(TrainerRepository trainerRepository, PokemonRepository pokemonRepository) {
        this.trainerRepository = trainerRepository;
        this.pokemonRepository = pokemonRepository;
    }

    public List<Trainer> list() {
        return trainerRepository.findAll(Sort.by("id"));
    }

    /** Pokémon do time, na ordem de {@code pokemonIds}; ids inexistentes são ignorados. */
    public List<Pokemon> team(Integer trainerId) {
        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new ResourceNotFoundException("Treinador " + trainerId + " não encontrado"));

        List<Integer> ids = trainer.getPokemonIds() == null ? List.of() : trainer.getPokemonIds();
        Map<Integer, Pokemon> byId = pokemonRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Pokemon::getId, Function.identity()));

        return ids.stream().map(byId::get).filter(Objects::nonNull).toList();
    }
}
