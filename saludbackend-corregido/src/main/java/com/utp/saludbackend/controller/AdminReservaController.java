package com.utp.saludbackend.controller;

import com.utp.saludbackend.dto.EstadoRequest;
import com.utp.saludbackend.dto.ReservaResponse;
import com.utp.saludbackend.entity.EstadoReserva;
import com.utp.saludbackend.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/reservas")
@RequiredArgsConstructor
public class AdminReservaController {

    private final ReservaService reservaService;

    @GetMapping
    public List<ReservaResponse> listar(
            @RequestParam(required = false) EstadoReserva estado,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return reservaService.listarTodas(estado, fecha);
    }

    @GetMapping("/{id}")
    public ReservaResponse obtener(@PathVariable Long id) {
        return reservaService.obtener(id);
    }

    @PutMapping("/{id}/estado")
    public ReservaResponse cambiarEstado(@PathVariable Long id,
                                         @Valid @RequestBody EstadoRequest request) {
        return reservaService.cambiarEstado(id, request.estado());
    }
}