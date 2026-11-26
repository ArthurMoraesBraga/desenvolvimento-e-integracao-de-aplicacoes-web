package com.example.pokedex.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Referência a um tipo embutida em {@link Pokemon}, no formato {@code {"id":5,"name":"Electric"}}.
 */
public class TypeRef {

    @NotNull
    private Integer id;

    @NotBlank
    private String name;

    public TypeRef() {
    }

    public TypeRef(Integer id, String name) {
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
