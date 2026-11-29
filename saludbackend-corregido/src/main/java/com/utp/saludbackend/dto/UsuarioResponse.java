package com.utp.saludbackend.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nombres,
        String apellidos,
        String email,
        String dni,
        String telefono,
        LocalDate fechaNacimiento,
        String rol,
        boolean activo,
        LocalDateTime creadoEn
) {
}