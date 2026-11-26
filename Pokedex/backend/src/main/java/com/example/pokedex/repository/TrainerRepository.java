package com.example.pokedex.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.example.pokedex.model.Trainer;

@Repository
public interface TrainerRepository extends MongoRepository<Trainer, Integer> {
}
