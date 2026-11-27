package com.example.pokedex.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;

/**
 * Cria o {@link MongoClient} explicitamente a partir da URI configurada
 * ({@code spring.data.mongodb.uri}).
 *
 * <p>Isso torna a conexao deterministica: o cliente e construido diretamente
 * da ConnectionString, sem depender da ordem de autoconfiguracao, que em alguns
 * ambientes caiu no default {@code localhost:27017} mesmo com a URI definida.</p>
 */
@Configuration
public class MongoConfig {

    private final String uri;

    public MongoConfig(@Value("${spring.data.mongodb.uri}") String uri) {
        this.uri = uri;
    }

    @Bean
    public MongoClient mongoClient() {
        ConnectionString connectionString = new ConnectionString(uri);
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(connectionString)
                .build();
        return MongoClients.create(settings);
    }
}
