package com.example.pokedex.exception;

/**
 * Corpo padrão de erro da API: {@code {"status":404,"error":"Not Found","message":"..."}}.
 */
public record ApiError(int status, String error, String message) {
}
