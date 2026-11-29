package com.utp.saludbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MedicoRequest(

        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120, message = "El nombre no puede pasar de 120 caracteres")
        String nombreCompleto,

        @NotBlank(message = "La colegiatura es obligatoria")
        @Size(max = 10, message = "La colegiatura no puede pasar de 10 caracteres")
        String colegiatura,

        @NotNull(message = "La especialidad es obligatoria")
        Long especialidadId,

        Boolean activo
) {
}