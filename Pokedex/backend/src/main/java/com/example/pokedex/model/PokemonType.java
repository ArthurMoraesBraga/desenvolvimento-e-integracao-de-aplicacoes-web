package com.example.pokedex.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Documento da coleção {@code types} (catálogo dos 18 tipos de Pokémon).
 */
@Document("types")
public class PokemonType {

    @Id
    private Integer id;

    @NotBlank
    private String name;

    public PokemonType() {
    }

    public PokemonType(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
