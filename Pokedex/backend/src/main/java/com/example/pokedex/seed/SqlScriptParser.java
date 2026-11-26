package com.example.pokedex.seed;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parser leve, específico para o {@code Script_Pokedex.sql}: extrai as linhas de
 * cada {@code INSERT INTO <tabela> ... VALUES (...), (...);} e quebra cada tupla
 * em campos, respeitando aspas simples e o escape SQL de aspas ({@code ''}).
 *
 * <p>Não é um parser SQL genérico; cobre apenas o que o script da atividade usa.</p>
 */
final class SqlScriptParser {

    private SqlScriptParser() {
    }

    /**
     * Retorna todas as tuplas (cada tupla é uma lista de campos como String) do
     * bloco {@code INSERT INTO <table> ... VALUES ...;}. Strings vêm sem as aspas
     * e com {@code ''} convertido para {@code '}.
     */
    static List<List<String>> parseInsert(String sql, String table) {
        String values = extractValuesSection(sql, table);
        if (values == null) {
            return List.of();
        }
        List<List<String>> rows = new ArrayList<>();
        for (String tuple : splitTopLevelTuples(values)) {
            rows.add(splitFields(tuple));
        }
        return rows;
    }

    /** Isola o texto entre {@code VALUES} e o {@code ;} que fecha o INSERT da tabela. */
    private static String extractValuesSection(String sql, String table) {
        Pattern p = Pattern.compile(
                "INSERT\\s+INTO\\s+" + Pattern.quote(table) + "\\b.*?VALUES\\s*(.*?);",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher m = p.matcher(sql);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }

    /**
     * Quebra a seção de VALUES em tuplas de nível superior {@code ( ... )},
     * ignorando parênteses/vírgulas que estejam dentro de uma string.
     */
    private static List<String> splitTopLevelTuples(String values) {
        List<String> tuples = new ArrayList<>();
        int depth = 0;
        boolean inString = false;
        StringBuilder current = new StringBuilder();
        char[] chars = values.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];
            if (inString) {
                current.append(c);
                if (c == '\'') {
                    // escape de aspas: '' -> aspas literal, permanece na string
                    if (i + 1 < chars.length && chars[i + 1] == '\'') {
                        current.append('\'');
                        i++;
                    } else {
                        inString = false;
                    }
                }
                continue;
            }
            switch (c) {
                case '\'' -> {
                    inString = true;
                    current.append(c);
                }
                case '(' -> {
                    depth++;
                    if (depth == 1) {
                        current.setLength(0); // começa nova tupla
                    } else {
                        current.append(c);
                    }
                }
                case ')' -> {
                    depth--;
                    if (depth == 0) {
                        tuples.add(current.toString());
                    } else {
                        current.append(c);
                    }
                }
                default -> {
                    if (depth >= 1) {
                        current.append(c);
                    }
                }
            }
        }
        return tuples;
    }

    /** Quebra uma tupla em campos por vírgulas de nível superior (fora de strings). */
    private static List<String> splitFields(String tuple) {
        List<String> fields = new ArrayList<>();
        boolean inString = false;
        StringBuilder current = new StringBuilder();
        char[] chars = tuple.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];
            if (inString) {
                if (c == '\'') {
                    if (i + 1 < chars.length && chars[i + 1] == '\'') {
                        current.append('\''); // '' -> '
                        i++;
                    } else {
                        inString = false;
                    }
                } else {
                    current.append(c);
                }
                continue;
            }
            if (c == '\'') {
                inString = true;
            } else if (c == ',') {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString().trim());
        return fields;
    }
}
