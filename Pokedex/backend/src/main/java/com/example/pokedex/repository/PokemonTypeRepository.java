package com.example.pokedex.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.example.pokedex.model.PokemonType;

@Repository
public interface PokemonTypeRepository extends MongoRepository<PokemonType, Integer> {
}
