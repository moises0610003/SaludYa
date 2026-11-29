package com.utp.saludbackend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record ReporteResponse(
        LocalDate desde,
        LocalDate hasta,
        long totalReservas,
        Map<String, Long> porEstado,
        List<ConteoItem> porMedico,
        List<ConteoItem> porServicio,
        BigDecimal ingresos
) {

    public record ConteoItem(String nombre, long total) {
    }
}