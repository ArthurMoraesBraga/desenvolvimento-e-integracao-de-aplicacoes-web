package com.example.pokedex.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.example.pokedex.exception.BusinessException;
import com.example.pokedex.exception.ResourceNotFoundException;
import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.PokemonType;
import com.example.pokedex.model.Trainer;
import com.example.pokedex.model.TypeRef;
import com.example.pokedex.repository.PokemonRepository;
import com.example.pokedex.repository.PokemonTypeRepository;
import com.example.pokedex.repository.TrainerRepository;

/**
 * Regras do CRUD de Pokémon.
 */
@Service
public class PokemonService {

    private static final int MAX_TYPES = 2;
    private static final Sort BY_ID = Sort.by("id");

    private final PokemonRepository pokemonRepository;
    private final PokemonTypeRepository typeRepository;
    private final TrainerRepository trainerRepository;

    public PokemonService(PokemonRepository pokemonRepository,
                          PokemonTypeRepository typeRepository,
                          TrainerRepository trainerRepository) {
        this.pokemonRepository = pokemonRepository;
        this.typeRepository = typeRepository;
        this.trainerRepository = trainerRepository;
    }

    /** Lista todos, filtrando opcionalmente por nome (contém) e/ou nome do tipo. */
    public List<Pokemon> list(String name, String type) {
        boolean hasName = name != null && !name.isBlank();
        boolean hasType = type != null && !type.isBlank();

        List<Pokemon> result;
        if (hasName) {
            result = pokemonRepository.findByNameContainingIgnoreCase(name.trim());
        } else if (hasType) {
            result = pokemonRepository.findByTypesName(type.trim());
        } else {
            return pokemonRepository.findAll(BY_ID);
        }

        if (hasName && hasType) {
            String typeName = type.trim();
            result = result.stream()
                    .filter(p -> p.getTypes().stream().anyMatch(t -> typeName.equalsIgnoreCase(t.getName())))
                    .toList();
        }
        return result.stream().sorted(Comparator.comparing(Pokemon::getId)).toList();
    }

    public Pokemon get(Integer id) {
        return pokemonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pokémon " + id + " não encontrado"));
    }

    /** Cadastra um Pokémon. Sem {@code id} no corpo, usa o próximo id livre (maior + 1). */
    public Pokemon create(Pokemon input) {
        Integer id = input.getId();
        if (id == null) {
            id = nextId();
        } else if (id < 1) {
            throw new BusinessException("id deve ser maior que zero");
        } else if (pokemonRepository.existsById(id)) {
            throw new BusinessException(HttpStatus.CONFLICT, "Já existe um Pokémon com id " + id);
        }

        Pokemon pokemon = normalize(input, id);
        return pokemonRepository.save(pokemon);
    }

    public Pokemon update(Integer id, Pokemon input) {
        if (!pokemonRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pokémon " + id + " não encontrado");
        }
        if (input.getId() != null && !input.getId().equals(id)) {
            throw new BusinessException("O id do corpo (" + input.getId() + ") difere do id da URL (" + id + ")");
        }
        return pokemonRepository.save(normalize(input, id));
    }

    /** Exclui o Pokémon e o remove dos times dos treinadores. */
    public void delete(Integer id) {
        if (!pokemonRepository.existsById(id)) {
            throw new ResourceNotFoundException("Pokémon " + id + " não encontrado");
        }
        pokemonRepository.deleteById(id);

        List<Trainer> changed = new ArrayList<>();
        for (Trainer trainer : trainerRepository.findAll()) {
            if (trainer.getPokemonIds() != null && trainer.getPokemonIds().removeIf(id::equals)) {
                changed.add(trainer);
            }
        }
        if (!changed.isEmpty()) {
            trainerRepository.saveAll(changed);
        }
    }

    private int nextId() {
        return pokemonRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .findFirst()
                .map(p -> p.getId() + 1)
                .orElse(1);
    }

    /**
     * Valida nome único e tipos (1 ou 2, existentes no catálogo) e monta o
     * documento a salvar. O nome do tipo sempre vem do catálogo {@code types}.
     */
    private Pokemon normalize(Pokemon input, Integer id) {
        String name = input.getName().trim();

        boolean duplicated = pokemonRepository.findAll().stream()
                .anyMatch(p -> !p.getId().equals(id) && p.getName().equalsIgnoreCase(name));
        if (duplicated) {
            throw new BusinessException(HttpStatus.CONFLICT, "Já existe um Pokémon chamado " + name);
        }

        Set<Integer> typeIds = input.getTypes().stream()
                .map(TypeRef::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (typeIds.isEmpty()) {
            throw new BusinessException("Informe pelo menos 1 tipo");
        }
        if (typeIds.size() > MAX_TYPES) {
            throw new BusinessException("Um Pokémon pode ter no máximo " + MAX_TYPES + " tipos");
        }

        Map<Integer, PokemonType> catalog = typeRepository.findAllById(typeIds).stream()
                .collect(Collectors.toMap(PokemonType::getId, Function.identity()));
        List<TypeRef> types = new ArrayList<>();
        for (Integer typeId : typeIds) {
            PokemonType type = catalog.get(typeId);
            if (type == null) {
                throw new BusinessException("Tipo " + typeId + " não existe");
            }
            types.add(new TypeRef(type.getId(), type.getName()));
        }

        return new Pokemon(id, name, input.getStats(), types);
    }
}
