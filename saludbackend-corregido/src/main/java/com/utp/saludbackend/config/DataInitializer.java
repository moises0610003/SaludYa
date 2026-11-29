package com.utp.saludbackend.config;

import com.utp.saludbackend.entity.Especialidad;
import com.utp.saludbackend.entity.NombreRol;
import com.utp.saludbackend.entity.Rol;
import com.utp.saludbackend.entity.Medico;
import com.utp.saludbackend.entity.Servicio;
import com.utp.saludbackend.entity.Usuario;
import com.utp.saludbackend.repository.EspecialidadRepository;
import com.utp.saludbackend.repository.MedicoRepository;
import com.utp.saludbackend.repository.RolRepository;
import com.utp.saludbackend.repository.ServicioRepository;
import com.utp.saludbackend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final EspecialidadRepository especialidadRepository;
    private final MedicoRepository medicoRepository;
    private final ServicioRepository servicioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:admin@salud.com}")
    private String adminEmail;

    @Value("${app.admin.password:Admin123*}")
    private String adminPassword;

    @Value("${app.demo.patient-password:}")
    private String demoPatientPassword;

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

        crearDatosDeDemostracion();
    }

    private void crearDatosDeDemostracion() {
        List<Especialidad> especialidades = especialidadRepository.findAll();
        if (especialidades.isEmpty()) return;

        List<String> medicos = List.of(
                "Dra. Ana Pérez", "Dr. Luis Ramírez", "Dra. Carla Mendoza", "Dr. Jorge Salazar",
                "Dra. Rosa Castillo", "Dr. Miguel Torres", "Dra. Elena Vargas", "Dr. Pablo Rojas",
                "Dra. Sofía Núñez", "Dr. Diego Flores");
        for (int i = 0; i < medicos.size(); i++) {
            String colegiatura = String.format("CMP%05d", i + 1001);
            if (!medicoRepository.existsByColegiatura(colegiatura)) {
                Medico medico = new Medico();
                medico.setNombreCompleto(medicos.get(i));
                medico.setColegiatura(colegiatura);
                medico.setEspecialidad(especialidades.get(i % especialidades.size()));
                medico.setActivo(true);
                medicoRepository.save(medico);
            }
        }

        for (int i = 0; i < 10; i++) {
            String nombre = "Consulta " + especialidades.get(i % especialidades.size()).getNombre() + " " + (i / especialidades.size() + 1);
            if (!servicioRepository.existsByNombre(nombre)) {
                Servicio servicio = new Servicio();
                servicio.setNombre(nombre);
                servicio.setDescripcion("Atención médica de demostración");
                servicio.setPrecio(BigDecimal.valueOf(45 + i * 5L));
                servicio.setDuracionMin(30);
                servicio.setEspecialidad(especialidades.get(i % especialidades.size()));
                servicio.setActivo(true);
                servicioRepository.save(servicio);
            }
        }

        if (demoPatientPassword == null || demoPatientPassword.isBlank()) return;
        Rol rolPaciente = rolRepository.findByNombre(NombreRol.PACIENTE).orElseThrow();
        for (int i = 1; i <= 10; i++) {
            String email = String.format("paciente%02d@salud.demo", i);
            if (!usuarioRepository.existsByEmail(email)) {
                Usuario paciente = new Usuario();
                paciente.setNombres("Paciente " + i);
                paciente.setApellidos("Demostración");
                paciente.setEmail(email);
                paciente.setPassword(passwordEncoder.encode(demoPatientPassword));
                paciente.setDni(String.format("%08d", 10000000 + i));
                paciente.setTelefono("999000" + String.format("%03d", i));
                paciente.setRol(rolPaciente);
                paciente.setActivo(true);
                usuarioRepository.save(paciente);
            }
        }
    }
}
