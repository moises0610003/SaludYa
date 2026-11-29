package com.utp.saludbackend.dto;

import com.utp.saludbackend.entity.EstadoReserva;
import jakarta.validation.constraints.NotNull;

public record EstadoRequest(

        @NotNull(message = "El estado es obligatorio")
        EstadoReserva estado
) {
}