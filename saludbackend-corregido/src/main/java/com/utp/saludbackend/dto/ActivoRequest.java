package com.utp.saludbackend.dto;

import jakarta.validation.constraints.NotNull;

public record ActivoRequest(

        @NotNull(message = "El campo activo es obligatorio")
        Boolean activo
) {
}