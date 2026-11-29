package com.utp.saludbackend.controller;

import com.utp.saludbackend.dto.ReservaRequest;
import com.utp.saludbackend.dto.ReservaResponse;
import com.utp.saludbackend.service.ReservaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;

    @PostMapping
    public ResponseEntity<ReservaResponse> crear(@Valid @RequestBody ReservaRequest request,
                                                 Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservaService.crear(principal.getName(), request));
    }

    @GetMapping("/mias")
    public List<ReservaResponse> misReservas(Principal principal) {
        return reservaService.misReservas(principal.getName());
    }

    @GetMapping("/disponibilidad")
    public List<LocalTime> disponibilidad(
            @RequestParam Long medicoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return reservaService.horariosDisponibles(medicoId, fecha);
    }

    @PutMapping("/{id}/cancelar")
    public ReservaResponse cancelar(@PathVariable Long id, Principal principal) {
        return reservaService.cancelarMia(id, principal.getName());
    }
}