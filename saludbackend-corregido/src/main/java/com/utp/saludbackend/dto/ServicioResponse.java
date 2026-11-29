package com.utp.saludbackend.dto;

import java.math.BigDecimal;

public record ServicioResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        Integer duracionMin,
        Long especialidadId,
        String especialidad,
        boolean activo
) {
}