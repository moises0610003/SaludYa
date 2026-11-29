package com.utp.saludbackend.config;

import com.utp.saludbackend.entity.Especialidad;
import com.utp.saludbackend.entity.NombreRol;
import com.utp.saludbackend.entity.Rol;
import com.utp.saludbackend.entity.Medico;
import com.utp.saludbackend.entity.Reserva;
import com.utp.saludbackend.entity.EstadoReserva;
import com.utp.saludbackend.entity.Servicio;
import com.utp.saludbackend.entity.Usuario;
import com.utp.saludbackend.repository.EspecialidadRepository;
import com.utp.saludbackend.repository.MedicoRepository;
import com.utp.saludbackend.repository.RolRepository;
import com.utp.saludbackend.repository.ReservaRepository;
import com.utp.saludbackend.repository.ServicioRepository;
import com.utp.saludbackend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final EspecialidadRepository especialidadRepository;
    private final MedicoRepository medicoRepository;
    private final ServicioRepository servicioRepository;
    private final ReservaRepository reservaRepository;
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
        List<PatientSeed> pacientes = List.of(
                new PatientSeed("Camila", "Rojas", "camila.rojas@salud.com", "74125801", "987421501"),
                new PatientSeed("Mateo", "García", "mateo.garcia@salud.com", "74125802", "987421502"),
                new PatientSeed("Valeria", "Quispe", "valeria.quispe@salud.com", "74125803", "987421503"),
                new PatientSeed("Sebastián", "López", "sebastian.lopez@salud.com", "74125804", "987421504"),
                new PatientSeed("Daniela", "Flores", "daniela.flores@salud.com", "74125805", "987421505"),
                new PatientSeed("Andrés", "Mendoza", "andres.mendoza@salud.com", "74125806", "987421506"),
                new PatientSeed("Luciana", "Torres", "luciana.torres@salud.com", "74125807", "987421507"),
                new PatientSeed("Diego", "Castillo", "diego.castillo@salud.com", "74125808", "987421508"),
                new PatientSeed("Mariana", "Vega", "mariana.vega@salud.com", "74125809", "987421509"),
                new PatientSeed("Renato", "Silva", "renato.silva@salud.com", "74125810", "987421510"));

        List<Usuario> pacientesCreados = new java.util.ArrayList<>();
        for (int i = 0; i < pacientes.size(); i++) {
            PatientSeed seed = pacientes.get(i);
            int numeroPaciente = i + 1;
            Usuario paciente = usuarioRepository.findByEmail(seed.email())
                    .orElseGet(() -> usuarioRepository.findByEmail(String.format("paciente%02d@salud.demo", numeroPaciente))
                            .orElseGet(Usuario::new));
            paciente.setNombres(seed.nombres());
            paciente.setApellidos(seed.apellidos());
            paciente.setEmail(seed.email());
            paciente.setPassword(passwordEncoder.encode(demoPatientPassword));
            paciente.setDni(seed.dni());
            paciente.setTelefono(seed.telefono());
            paciente.setFechaNacimiento(LocalDate.of(1990 + i, (i % 12) + 1, (i % 27) + 1));
            paciente.setRol(rolPaciente);
            paciente.setActivo(true);
            pacientesCreados.add(usuarioRepository.save(paciente));
        }

        crearCitasDeDemostracion(pacientesCreados);
    }

    private void crearCitasDeDemostracion(List<Usuario> pacientes) {
        List<Medico> medicos = medicoRepository.findByActivoTrue();
        List<Servicio> servicios = servicioRepository.findByActivoTrue();
        if (medicos.isEmpty() || servicios.isEmpty()) return;

        int anio = LocalDate.now().getYear();
        List<LocalDate> fechas = List.of(
                LocalDate.of(anio, 10, 3), LocalDate.of(anio, 10, 9), LocalDate.of(anio, 10, 16),
                LocalDate.of(anio, 10, 23), LocalDate.of(anio, 10, 30), LocalDate.of(anio, 11, 4),
                LocalDate.of(anio, 11, 11), LocalDate.of(anio, 11, 18), LocalDate.of(anio, 11, 25),
                LocalDate.of(anio, 11, 30), LocalDate.of(anio, 12, 2), LocalDate.of(anio, 12, 5),
                LocalDate.of(anio, 12, 9), LocalDate.of(anio, 12, 12), LocalDate.of(anio, 12, 16),
                LocalDate.of(anio, 12, 19), LocalDate.of(anio, 12, 23), LocalDate.of(anio, 12, 27));
        List<EstadoReserva> estados = List.of(
                EstadoReserva.ATENDIDA, EstadoReserva.ATENDIDA, EstadoReserva.CANCELADA,
                EstadoReserva.ATENDIDA, EstadoReserva.CANCELADA, EstadoReserva.ATENDIDA,
                EstadoReserva.ATENDIDA, EstadoReserva.ATENDIDA, EstadoReserva.CANCELADA,
                EstadoReserva.CONFIRMADA, EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA,
                EstadoReserva.PENDIENTE, EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA,
                EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA, EstadoReserva.PENDIENTE);
        for (int i = 0; i < fechas.size(); i++) {
            Medico medico = medicos.get(i % medicos.size());
            Servicio servicio = servicios.stream()
                    .filter(s -> s.getEspecialidad().getId().equals(medico.getEspecialidad().getId()))
                    .findFirst().orElse(null);
            LocalTime hora = LocalTime.of(8 + (i % 8), i % 2 == 0 ? 0 : 30);
            if (servicio == null || reservaRepository.existsByMedicoIdAndFechaAndHora(medico.getId(), fechas.get(i), hora)) continue;
            Reserva reserva = new Reserva();
            reserva.setPaciente(pacientes.get(i % pacientes.size()));
            reserva.setMedico(medico);
            reserva.setServicio(servicio);
            reserva.setFecha(fechas.get(i));
            reserva.setHora(hora);
            reserva.setEstado(estados.get(i));
            reserva.setMotivo("Consulta de seguimiento");
            reservaRepository.save(reserva);
        }
    }

    private record PatientSeed(String nombres, String apellidos, String email, String dni, String telefono) {
    }
}
