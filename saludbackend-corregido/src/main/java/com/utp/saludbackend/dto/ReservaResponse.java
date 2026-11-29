package com.utp.saludbackend.dto;

import com.utp.saludbackend.entity.EstadoReserva;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ReservaResponse(
        Long id,
        Long pacienteId,
        String paciente,
        Long medicoId,
        String medico,
        String especialidad,
        Long servicioId,
        String servicio,
        BigDecimal precio,
        LocalDate fecha,
        LocalTime hora,
        EstadoReserva estado,
        String motivo,
        LocalDateTime creadaEn
) {
}