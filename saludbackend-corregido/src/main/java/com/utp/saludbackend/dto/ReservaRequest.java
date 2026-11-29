package com.utp.saludbackend.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservaRequest(

        @NotNull(message = "El médico es obligatorio")
        Long medicoId,

        @NotNull(message = "El servicio es obligatorio")
        Long servicioId,

        @NotNull(message = "La fecha es obligatoria")
        @FutureOrPresent(message = "La fecha no puede ser anterior a hoy")
        LocalDate fecha,

        @NotNull(message = "La hora es obligatoria")
        LocalTime hora,

        @Size(max = 255, message = "El motivo no puede pasar de 255 caracteres")
        String motivo
) {
}