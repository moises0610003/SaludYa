package com.utp.saludbackend.dto;

import java.util.List;

public record AgendaMedicoResponse(boolean configurado, List<HorarioMedicoResponse> horarios) {
}
