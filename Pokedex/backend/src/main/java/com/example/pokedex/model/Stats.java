package com.example.pokedex.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Estatísticas base de um Pokémon. Classe embutida dentro de {@link Pokemon}.
 *
 * <p>Os nomes dos campos são serializados exatamente como o frontend espera:
 * {@code hp, attack, defense, specialAttack, specialDefense, speed}.</p>
 */
public class Stats {

    @Min(1)
    @Max(255)
    private int hp;

    @Min(1)
    @Max(255)
    private int attack;

    @Min(1)
    @Max(255)
    private int defense;

    @Min(1)
    @Max(255)
    private int specialAttack;

    @Min(1)
    @Max(255)
    private int specialDefense;

    @Min(1)
    @Max(255)
    private int speed;

    public Stats() {
    }

    public Stats(int hp, int attack, int defense, int specialAttack, int specialDefense, int speed) {
        this.hp = hp;
        this.attack = attack;
        this.defense = defense;
        this.specialAttack = specialAttack;
        this.specialDefense = specialDefense;
        this.speed = speed;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getAttack() {
        return attack;
    }

    public void setAttack(int attack) {
        this.attack = attack;
    }

    public int getDefense() {
        return defense;
    }

    public void setDefense(int defense) {
        this.defense = defense;
    }

    public int getSpecialAttack() {
        return specialAttack;
    }

    public void setSpecialAttack(int specialAttack) {
        this.specialAttack = specialAttack;
    }

    public int getSpecialDefense() {
        return specialDefense;
    }

    public void setSpecialDefense(int specialDefense) {
        this.specialDefense = specialDefense;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }
}
