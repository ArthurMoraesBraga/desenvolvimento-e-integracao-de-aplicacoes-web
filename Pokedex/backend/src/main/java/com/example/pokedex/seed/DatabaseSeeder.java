package com.example.pokedex.seed;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import com.example.pokedex.model.Pokemon;
import com.example.pokedex.model.PokemonType;
import com.example.pokedex.model.Stats;
import com.example.pokedex.model.Trainer;
import com.example.pokedex.model.TypeRef;
import com.example.pokedex.repository.PokemonRepository;
import com.example.pokedex.repository.PokemonTypeRepository;
import com.example.pokedex.repository.TrainerRepository;

/**
 * Popula o MongoDB a partir do {@code Script_Pokedex.sql} (lido do classpath)
 * caso a coleção {@code pokemons} esteja vazia.
 *
 * <p>Monta:
 * <ul>
 *   <li>{@code pokemons} — com os tipos embutidos (Rel_Pokemon_Type + Types);</li>
 *   <li>{@code types} — o catálogo dos 18 tipos;</li>
 *   <li>{@code trainers} — com {@code pokemonIds} (Rel_Trainer_Pokemon).</li>
 * </ul>
 */
@Component
public class DatabaseSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseSeeder.class);
    private static final String SCRIPT_PATH = "data/Script_Pokedex.sql";

    private final PokemonRepository pokemonRepository;
    private final PokemonTypeRepository pokemonTypeRepository;
    private final TrainerRepository trainerRepository;

    public DatabaseSeeder(PokemonRepository pokemonRepository,
                          PokemonTypeRepository pokemonTypeRepository,
                          TrainerRepository trainerRepository) {
        this.pokemonRepository = pokemonRepository;
        this.pokemonTypeRepository = pokemonTypeRepository;
        this.trainerRepository = trainerRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (pokemonRepository.count() > 0) {
            log.info("Seed ignorado: coleção 'pokemons' já possui {} documento(s).",
                    pokemonRepository.count());
            return;
        }

        String sql = readScript();

        // 1) Tipos (id -> nome)
        Map<Integer, String> typeNames = new LinkedHashMap<>();
        List<PokemonType> types = new ArrayList<>();
        for (List<String> row : SqlScriptParser.parseInsert(sql, "Types")) {
            int id = Integer.parseInt(row.get(0));
            String name = row.get(1);
            typeNames.put(id, name);
            types.add(new PokemonType(id, name));
        }

        // 2) Relação Pokémon -> Tipos (preserva a ordem do script)
        Map<Integer, List<TypeRef>> typesByPokemon = new LinkedHashMap<>();
        for (List<String> row : SqlScriptParser.parseInsert(sql, "Rel_Pokemon_Type")) {
            int pokemonId = Integer.parseInt(row.get(0));
            int typeId = Integer.parseInt(row.get(1));
            String typeName = typeNames.get(typeId);
            typesByPokemon
                    .computeIfAbsent(pokemonId, k -> new ArrayList<>())
                    .add(new TypeRef(typeId, typeName));
        }

        // 3) Pokémon (com tipos embutidos)
        List<Pokemon> pokemons = new ArrayList<>();
        for (List<String> row : SqlScriptParser.parseInsert(sql, "Pokemon")) {
            int id = Integer.parseInt(row.get(0));
            String name = row.get(1);
            Stats stats = new Stats(
                    Integer.parseInt(row.get(2)),  // hp
                    Integer.parseInt(row.get(3)),  // attack
                    Integer.parseInt(row.get(4)),  // defense
                    Integer.parseInt(row.get(5)),  // specialAttack
                    Integer.parseInt(row.get(6)),  // specialDefense
                    Integer.parseInt(row.get(7))); // speed
            List<TypeRef> pokemonTypes = typesByPokemon.getOrDefault(id, new ArrayList<>());
            pokemons.add(new Pokemon(id, name, stats, pokemonTypes));
        }

        // 4) Relação Treinador -> Pokémon (preserva ordem, evita duplicados por treinador)
        Map<Integer, List<Integer>> pokemonsByTrainer = new LinkedHashMap<>();
        for (List<String> row : SqlScriptParser.parseInsert(sql, "Rel_Trainer_Pokemon")) {
            int trainerId = Integer.parseInt(row.get(0));
            int pokemonId = Integer.parseInt(row.get(1));
            List<Integer> ids = pokemonsByTrainer.computeIfAbsent(trainerId, k -> new ArrayList<>());
            if (!ids.contains(pokemonId)) {
                ids.add(pokemonId);
            }
        }

        // 5) Treinadores (com pokemonIds)
        List<Trainer> trainers = new ArrayList<>();
        for (List<String> row : SqlScriptParser.parseInsert(sql, "Trainers")) {
            int id = Integer.parseInt(row.get(0));
            String name = row.get(1);
            int badges = Integer.parseInt(row.get(2));
            List<Integer> ids = pokemonsByTrainer.getOrDefault(id, new ArrayList<>());
            trainers.add(new Trainer(id, name, badges, ids));
        }

        pokemonTypeRepository.saveAll(types);
        pokemonRepository.saveAll(pokemons);
        trainerRepository.saveAll(trainers);

        log.info("Seed concluído: {} tipos, {} pokémons, {} treinadores inseridos.",
                types.size(), pokemons.size(), trainers.size());
    }

    private String readScript() throws IOException {
        ClassPathResource resource = new ClassPathResource(SCRIPT_PATH);
        try (var in = resource.getInputStream()) {
            return StreamUtils.copyToString(in, StandardCharsets.UTF_8);
        }
    }
}
