package com.utp.saludbackend.controller;

import com.utp.saludbackend.dto.AgendaMedicoResponse;
import com.utp.saludbackend.dto.HorarioMedicoRequest;
import com.utp.saludbackend.service.AgendaMedicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/medicos/{medicoId}/agenda")
@RequiredArgsConstructor
public class AdminAgendaMedicoController {

    private final AgendaMedicoService agendaMedicoService;

    @GetMapping
    public AgendaMedicoResponse obtener(@PathVariable Long medicoId) {
        return agendaMedicoService.obtener(medicoId);
    }

    @PutMapping
    public AgendaMedicoResponse reemplazar(@PathVariable Long medicoId,
                                           @Valid @RequestBody List<@Valid HorarioMedicoRequest> horarios) {
        return agendaMedicoService.reemplazar(medicoId, horarios);
    }
}
