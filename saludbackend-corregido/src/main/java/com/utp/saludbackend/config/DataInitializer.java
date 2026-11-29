package com.utp.saludbackend.config;

import com.utp.saludbackend.entity.Especialidad;
import com.utp.saludbackend.entity.NombreRol;
import com.utp.saludbackend.entity.Rol;
import com.utp.saludbackend.entity.Usuario;
import com.utp.saludbackend.repository.EspecialidadRepository;
import com.utp.saludbackend.repository.RolRepository;
import com.utp.saludbackend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final EspecialidadRepository especialidadRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@salud.com}")
    private String adminEmail;

    @Value("${app.admin.password:Admin123*}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        for (NombreRol nombre : NombreRol.values()) {
            if (rolRepository.findByNombre(nombre).isEmpty()) {
                rolRepository.save(new Rol(null, nombre));
            }
        }

        if (!usuarioRepository.existsByEmail(adminEmail)) {
            Rol rolAdmin = rolRepository.findByNombre(NombreRol.ADMIN).orElseThrow();
            Usuario admin = new Usuario();
            admin.setNombres("Administrador");
            admin.setApellidos("del Sistema");
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setDni("00000000");
            admin.setRol(rolAdmin);
            usuarioRepository.save(admin);
        }

        for (String nombre : List.of("Medicina General", "Pediatría", "Cardiología")) {
            if (!especialidadRepository.existsByNombre(nombre)) {
                Especialidad especialidad = new Especialidad();
                especialidad.setNombre(nombre);
                especialidadRepository.save(especialidad);
            }
        }
    }
}