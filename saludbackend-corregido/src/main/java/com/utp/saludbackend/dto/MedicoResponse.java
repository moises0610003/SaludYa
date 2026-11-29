package com.utp.saludbackend.dto;

public record MedicoResponse(
        Long id,
        String nombreCompleto,
        String colegiatura,
        Long especialidadId,
        String especialidad,
        boolean activo
) {
}