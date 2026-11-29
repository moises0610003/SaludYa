package com.utp.saludbackend.dto;

import java.time.LocalTime;

public record HorarioMedicoResponse(int diaSemana, LocalTime horaInicio, LocalTime horaFin) {
}
