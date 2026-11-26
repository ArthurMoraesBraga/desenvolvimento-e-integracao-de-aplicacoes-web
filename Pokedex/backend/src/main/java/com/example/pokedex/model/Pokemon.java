package com.example.pokedex.model;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * Documento da coleção {@code pokemons}.
 *
 * <p>Serializa exatamente no formato que o frontend consome:</p>
 * <pre>
 * {"id":25,"name":"Pikachu","stats":{"hp":35,"attack":55,"defense":30,
 *  "specialAttack":50,"specialDefense":40,"speed":90},
 *  "types":[{"id":5,"name":"Electric"}]}
 * </pre>
 */
@Document("pokemons")
public class Pokemon {

    @Id
    private Integer id;

    @NotBlank
    private String name;

    @Valid
    @NotNull
    private Stats stats;

    @Valid
    @NotEmpty
    private List<TypeRef> types = new ArrayList<>();

    public Pokemon() {
    }

    public Pokemon(Integer id, String name, Stats stats, List<TypeRef> types) {
        this.id = id;
        this.name = name;
        this.stats = stats;
        this.types = types;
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

    public Stats getStats() {
        return stats;
    }

    public void setStats(Stats stats) {
        this.stats = stats;
    }

    public List<TypeRef> getTypes() {
        return types;
    }

    public void setTypes(List<TypeRef> types) {
        this.types = types;
    }
}
