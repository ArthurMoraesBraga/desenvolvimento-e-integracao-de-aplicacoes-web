package com.example.pokedex.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.example.pokedex.model.Pokemon;

@Repository
public interface PokemonRepository extends MongoRepository<Pokemon, Integer> {

    /** Busca por nome (contém, ignorando maiúsculas/minúsculas). */
    List<Pokemon> findByNameContainingIgnoreCase(String name);

    /** Busca os Pokémon que possuem o tipo informado (pelo nome do tipo embutido). */
    List<Pokemon> findByTypesName(String typeName);
}
