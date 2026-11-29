package com.utp.saludbackend.dto;

public record AuthResponse(
        String token,
        String tipo,
        Long id,
        String nombres,
        String apellidos,
        String email,
        String rol
) {
}