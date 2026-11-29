package com.utp.saludbackend.controller;

import com.utp.saludbackend.dto.ActivoRequest;
import com.utp.saludbackend.dto.UsuarioResponse;
import com.utp.saludbackend.entity.NombreRol;
import com.utp.saludbackend.service.AdminUsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/admin/usuarios")
@RequiredArgsConstructor
public class AdminUsuarioController {

    private final AdminUsuarioService adminUsuarioService;

    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) NombreRol rol,
                                        @RequestParam(required = false) String buscar) {
        return adminUsuarioService.listar(rol, buscar);
    }

    @GetMapping("/{id}")
    public UsuarioResponse obtener(@PathVariable Long id) {
        return adminUsuarioService.obtener(id);
    }

    @PutMapping("/{id}/activo")
    public UsuarioResponse cambiarActivo(@PathVariable Long id,
                                         @Valid @RequestBody ActivoRequest request,
                                         Principal principal) {
        return adminUsuarioService.cambiarActivo(id, request.activo(), principal.getName());
    }
}