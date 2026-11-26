package com.example.pokedex.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.StreamUtils;

/**
 * Testes unitários do parser do script SQL. Não sobe o contexto Spring nem exige
 * MongoDB, então rodam em qualquer ambiente de build.
 */
class SqlScriptParserTests {

    @Test
    void parseInsertHandlesEscapedQuotesAndSpaces() {
        String sql = """
                INSERT INTO Pokemon
                    (`ID_Pokemon`, `Pokemon`, `HP`, `Attack`, `Defense`, `Special_Attack`, `Special_Defense`, `Speed`)
                VALUES
                    (25, 'Pikachu', 35, 55, 30, 50, 40, 90),
                    (83, 'Farfetch''d', 52, 65, 55, 58, 62, 60),
                    (122, 'Mr. Mime', 40, 45, 65, 100, 120, 90)
                ;
                """;

        List<List<String>> rows = SqlScriptParser.parseInsert(sql, "Pokemon");

        assertEquals(3, rows.size());
        assertEquals("Pikachu", rows.get(0).get(1));
        assertEquals("35", rows.get(0).get(2));
        assertEquals("Farfetch'd", rows.get(1).get(1));
        assertEquals("Mr. Mime", rows.get(2).get(1));
        assertEquals(8, rows.get(0).size());
    }

    @Test
    void parseInsertIsolatesTheRequestedTable() {
        String sql = """
                INSERT INTO Types (`ID_Type`, `Type`) VALUES (5, 'Electric');
                INSERT INTO Rel_Pokemon_Type (`ID_Pokemon`, `ID_Type`) VALUES (25, 5);
                """;

        assertEquals(1, SqlScriptParser.parseInsert(sql, "Types").size());
        assertEquals("Electric", SqlScriptParser.parseInsert(sql, "Types").get(0).get(1));
        assertEquals(1, SqlScriptParser.parseInsert(sql, "Rel_Pokemon_Type").size());
    }

    @Test
    void parsesRealScriptWithExpectedCounts() throws Exception {
        String sql;
        try (var in = new ClassPathResource("data/Script_Pokedex.sql").getInputStream()) {
            sql = StreamUtils.copyToString(in, StandardCharsets.UTF_8);
        }

        assertEquals(151, SqlScriptParser.parseInsert(sql, "Pokemon").size());
        assertEquals(18, SqlScriptParser.parseInsert(sql, "Types").size());
        assertEquals(12, SqlScriptParser.parseInsert(sql, "Trainers").size());
        assertEquals(214, SqlScriptParser.parseInsert(sql, "Rel_Pokemon_Type").size());

        // Pikachu (id 25): stats e tipo Electric embutido corretamente.
        List<String> pikachu = SqlScriptParser.parseInsert(sql, "Pokemon").get(24);
        assertEquals("25", pikachu.get(0));
        assertEquals("Pikachu", pikachu.get(1));
        assertEquals("90", pikachu.get(7)); // speed
    }
}
