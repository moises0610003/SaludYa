package com.utp.saludbackend.dto;

import java.util.List;
import java.util.Map;

public record DashboardAdminResponse(
        long reservasHoy,
        long reservasPendientes,
        long totalPacientes,
        long serviciosActivos,
        long medicosActivos,
        Map<String, Long> reservasPorEstado,
        List<ReservasPorMes> reservasPorMes,
        List<ReservaResponse> ultimasReservas
) {

    public record ReservasPorMes(String mes, long total) {
    }
}