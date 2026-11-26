package com.example.pokedex.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

import com.example.pokedex.exception.BusinessException;
import com.example.pokedex.exception.ResourceNotFoundException;
import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.PokemonType;
import com.example.pokedex.model.Stats;
import com.example.pokedex.model.Trainer;
import com.example.pokedex.model.TypeRef;
import com.example.pokedex.repository.PokemonRepository;
import com.example.pokedex.repository.PokemonTypeRepository;
import com.example.pokedex.repository.TrainerRepository;

/** Testes unitários das regras do CRUD (repositórios mockados, sem MongoDB). */
class PokemonServiceTests {

    private PokemonRepository pokemonRepository;
    private PokemonTypeRepository typeRepository;
    private TrainerRepository trainerRepository;
    private PokemonService service;

    private final Pokemon pikachu = new Pokemon(25, "Pikachu", stats(), new ArrayList<>(List.of(new TypeRef(5, "Electric"))));
    private final Pokemon mew = new Pokemon(151, "Mew", stats(), new ArrayList<>(List.of(new TypeRef(11, "Psychic"))));

    @BeforeEach
    void setUp() {
        pokemonRepository = mock(PokemonRepository.class);
        typeRepository = mock(PokemonTypeRepository.class);
        trainerRepository = mock(TrainerRepository.class);
        service = new PokemonService(pokemonRepository, typeRepository, trainerRepository);

        when(pokemonRepository.findAll()).thenReturn(List.of(pikachu, mew));
        when(pokemonRepository.findAll(any(Sort.class))).thenReturn(List.of(mew, pikachu));
        when(typeRepository.findAllById(anyIterable())).thenReturn(List.of(
                new PokemonType(4, "Grass"), new PokemonType(5, "Electric")));
        when(pokemonRepository.save(any(Pokemon.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private static Stats stats() {
        return new Stats(45, 49, 65, 49, 65, 45);
    }

    private static Pokemon input(String name, TypeRef... types) {
        return new Pokemon(null, name, stats(), new ArrayList<>(List.of(types)));
    }

    @Test
    void createUsesNextIdAndTypeNamesFromCatalog() {
        Pokemon saved = service.create(input("  Chikorita ", new TypeRef(4, "nome errado")));

        assertEquals(152, saved.getId());
        assertEquals("Chikorita", saved.getName());
        assertEquals("Grass", saved.getTypes().get(0).getName());
    }

    @Test
    void createRejectsDuplicatedNameIgnoringCase() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.create(input("pikachu", new TypeRef(5, "Electric"))));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void createRejectsMoreThanTwoTypes() {
        assertThrows(BusinessException.class, () -> service.create(
                input("Tri", new TypeRef(4, "Grass"), new TypeRef(5, "Electric"), new TypeRef(1, "Normal"))));
    }

    @Test
    void createRejectsUnknownType() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.create(input("Novo", new TypeRef(99, "X"))));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void updateKeepsOwnNameAndRejectsIdMismatch() {
        when(pokemonRepository.existsById(25)).thenReturn(true);

        Pokemon updated = service.update(25, input("Pikachu", new TypeRef(5, "Electric")));
        assertEquals(25, updated.getId());

        Pokemon wrongId = input("Pikachu", new TypeRef(5, "Electric"));
        wrongId.setId(26);
        assertThrows(BusinessException.class, () -> service.update(25, wrongId));
    }

    @Test
    void updateMissingPokemonIsNotFound() {
        when(pokemonRepository.existsById(999)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class,
                () -> service.update(999, input("X", new TypeRef(5, "Electric"))));
        verify(pokemonRepository, never()).save(any());
    }

    @Test
    void deleteRemovesPokemonFromTrainerTeams() {
        Trainer ash = new Trainer(1, "Ash", 9, new ArrayList<>(List.of(25, 3)));
        Trainer brock = new Trainer(2, "Brock", 1, new ArrayList<>(List.of(74)));
        when(pokemonRepository.existsById(25)).thenReturn(true);
        when(trainerRepository.findAll()).thenReturn(List.of(ash, brock));

        service.delete(25);

        verify(pokemonRepository).deleteById(25);
        assertEquals(List.of(3), ash.getPokemonIds());
        verify(trainerRepository).saveAll(List.of(ash));
    }
}
