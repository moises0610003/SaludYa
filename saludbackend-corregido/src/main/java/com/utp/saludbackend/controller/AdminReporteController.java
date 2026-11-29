package com.utp.saludbackend.controller;

import com.utp.saludbackend.dto.DashboardAdminResponse;
import com.utp.saludbackend.dto.ReporteResponse;
import com.utp.saludbackend.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminReporteController {

    private final ReporteService reporteService;

    @GetMapping("/dashboard")
    public DashboardAdminResponse dashboard() {
        return reporteService.dashboard();
    }

    @GetMapping("/reportes")
    public ReporteResponse reporte(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return reporteService.reporte(desde, hasta);
    }
}