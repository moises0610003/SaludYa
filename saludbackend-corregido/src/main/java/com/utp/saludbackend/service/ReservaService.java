package com.utp.saludbackend.service;

import com.utp.saludbackend.dto.ReservaRequest;
import com.utp.saludbackend.dto.ReservaResponse;
import com.utp.saludbackend.entity.EstadoReserva;
import com.utp.saludbackend.entity.HorarioMedico;
import com.utp.saludbackend.entity.Medico;
import com.utp.saludbackend.entity.Reserva;
import com.utp.saludbackend.entity.Servicio;
import com.utp.saludbackend.entity.Usuario;
import com.utp.saludbackend.exception.RecursoDuplicadoException;
import com.utp.saludbackend.exception.RecursoNoEncontradoException;
import com.utp.saludbackend.exception.ReglaNegocioException;
import com.utp.saludbackend.repository.MedicoRepository;
import com.utp.saludbackend.repository.HorarioMedicoRepository;
import com.utp.saludbackend.repository.ReservaRepository;
import com.utp.saludbackend.repository.ServicioRepository;
import com.utp.saludbackend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class ReservaService {

    private static final LocalTime HORA_INICIO = LocalTime.of(8, 0);
    private static final LocalTime HORA_FIN = LocalTime.of(18, 0);
    private static final int INTERVALO_MIN = 30;

    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MedicoRepository medicoRepository;
    private final HorarioMedicoRepository horarioMedicoRepository;
    private final ServicioRepository servicioRepository;

    // ---------- Paciente ----------

    @Transactional
    public ReservaResponse crear(String emailPaciente, ReservaRequest request) {
        Usuario paciente = usuarioRepository.findByEmail(emailPaciente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Paciente no encontrado"));
        Medico medico = medicoRepository.findById(request.medicoId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Médico no encontrado con id " + request.medicoId()));
        Servicio servicio = servicioRepository.findById(request.servicioId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Servicio no encontrado con id " + request.servicioId()));

        if (!medico.isActivo()) {
            throw new ReglaNegocioException("El médico no está disponible");
        }
        if (!servicio.isActivo()) {
            throw new ReglaNegocioException("El servicio no está disponible");
        }
        if (!servicio.getEspecialidad().getId().equals(medico.getEspecialidad().getId())) {
            throw new ReglaNegocioException("El servicio no corresponde a la especialidad del médico");
        }

        validarHorario(medico, request.fecha(), request.hora());

        if (reservaRepository.existsByMedicoIdAndFechaAndHoraAndEstadoNot(
                medico.getId(), request.fecha(), request.hora(), EstadoReserva.CANCELADA)) {
            throw new RecursoDuplicadoException("Ese horario ya está reservado para el médico");
        }

        Reserva reserva = new Reserva();
        reserva.setPaciente(paciente);
        reserva.setMedico(medico);
        reserva.setServicio(servicio);
        reserva.setFecha(request.fecha());
        reserva.setHora(request.hora());
        reserva.setMotivo(request.motivo());
        return aRespuesta(reservaRepository.save(reserva));
    }

    public List<ReservaResponse> misReservas(String emailPaciente) {
        return reservaRepository.findByPacienteEmailOrderByFechaDescHoraDesc(emailPaciente)
                .stream().map(this::aRespuesta).toList();
    }

    @Transactional
    public ReservaResponse cancelarMia(Long id, String emailPaciente) {
        Reserva reserva = reservaRepository.findByIdAndPacienteEmail(id, emailPaciente)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada con id " + id));

        if (reserva.getEstado() != EstadoReserva.PENDIENTE
                && reserva.getEstado() != EstadoReserva.CONFIRMADA) {
            throw new ReglaNegocioException("Solo se pueden cancelar reservas pendientes o confirmadas");
        }
        if (LocalDateTime.of(reserva.getFecha(), reserva.getHora()).isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("No se puede cancelar una reserva que ya pasó");
        }

        reserva.setEstado(EstadoReserva.CANCELADA);
        return aRespuesta(reservaRepository.save(reserva));
    }

    public List<LocalTime> horariosDisponibles(Long medicoId, LocalDate fecha) {
        Medico medico = medicoRepository.findById(medicoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Médico no encontrado con id " + medicoId));
        if (!medico.isActivo()) {
            throw new ReglaNegocioException("El médico no está disponible");
        }

         Set<LocalTime> ocupados = new HashSet<>();
             for (Reserva r : reservaRepository
                     .findByMedicoIdAndFechaAndEstadoNot(medicoId, fecha, EstadoReserva.CANCELADA)) {
                 ocupados.add(r.getHora());
            }

        List<HorarioMedico> horarios = medico.isHorarioConfigurado()
                ? horarioMedicoRepository.findByMedicoIdAndDiaSemana(medicoId, fecha.getDayOfWeek().getValue())
                : List.of();
        if (medico.isHorarioConfigurado() && horarios.isEmpty()) {
            return List.of();
        }
        LocalTime inicio = medico.isHorarioConfigurado() ? horarios.get(0).getHoraInicio() : HORA_INICIO;
        LocalTime fin = medico.isHorarioConfigurado() ? horarios.get(0).getHoraFin() : HORA_FIN;

        LocalDateTime ahora = LocalDateTime.now();
        List<LocalTime> libres = new ArrayList<>();
        for (LocalTime h = inicio; h.isBefore(fin); h = h.plusMinutes(INTERVALO_MIN)) {
            boolean pasado = LocalDateTime.of(fecha, h).isBefore(ahora);
            if (!ocupados.contains(h) && !pasado) {
                libres.add(h);
            }
        }
        return libres;
    }

    // ---------- Admin ----------

    public List<ReservaResponse> listarTodas(EstadoReserva estado, LocalDate fecha) {
        List<Reserva> reservas;
        if (estado != null && fecha != null) {
            reservas = reservaRepository.findByEstadoAndFechaOrderByHoraAsc(estado, fecha);
        } else if (estado != null) {
            reservas = reservaRepository.findByEstadoOrderByFechaDescHoraDesc(estado);
        } else if (fecha != null) {
            reservas = reservaRepository.buscarPorFecha(fecha);
        } else {
            reservas = reservaRepository.findAllByOrderByFechaDescHoraDesc();
        }
        return reservas.stream().map(this::aRespuesta).toList();
    }

    public ReservaResponse obtener(Long id) {
        return aRespuesta(buscarEntidad(id));
        }

        public List<ReservaResponse> ultimas() {
        return reservaRepository.findTop5ByOrderByCreadaEnDesc()
                .stream().map(this::aRespuesta).toList();
        }

    @Transactional
    public ReservaResponse cambiarEstado(Long id, EstadoReserva nuevo) {
        Reserva reserva = buscarEntidad(id);
        EstadoReserva actual = reserva.getEstado();

        boolean permitido = switch (actual) {
            case PENDIENTE -> nuevo == EstadoReserva.CONFIRMADA || nuevo == EstadoReserva.CANCELADA;
            case CONFIRMADA -> nuevo == EstadoReserva.ATENDIDA || nuevo == EstadoReserva.CANCELADA;
            case ATENDIDA, CANCELADA -> false;
        };
        if (!permitido) {
            throw new ReglaNegocioException("No se puede pasar de " + actual + " a " + nuevo);
        }

        reserva.setEstado(nuevo);
        return aRespuesta(reservaRepository.save(reserva));
    }

    // ---------- Apoyo ----------

    private Reserva buscarEntidad(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada con id " + id));
    }

    private void validarHorario(Medico medico, LocalDate fecha, LocalTime hora) {
        if (hora.getMinute() % INTERVALO_MIN != 0 || hora.getSecond() != 0 || hora.getNano() != 0) {
            throw new ReglaNegocioException(
                    "La hora debe ser en bloques de 30 minutos, por ejemplo 09:00 o 09:30");
        }
        boolean dentroDelHorario;
        if (medico.isHorarioConfigurado()) {
            dentroDelHorario = horarioMedicoRepository
                    .findByMedicoIdAndDiaSemana(medico.getId(), fecha.getDayOfWeek().getValue())
                    .stream()
                    .anyMatch(h -> !hora.isBefore(h.getHoraInicio()) && hora.isBefore(h.getHoraFin()));
        } else {
            dentroDelHorario = !hora.isBefore(HORA_INICIO) && hora.isBefore(HORA_FIN);
        }
        if (!dentroDelHorario) {
            throw new ReglaNegocioException("El horario elegido está fuera de la agenda de atención del médico");
        }
        if (LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("No se puede reservar en una fecha u hora pasada");
        }
    }

    private ReservaResponse aRespuesta(Reserva r) {
        return new ReservaResponse(
                r.getId(),
                r.getPaciente().getId(),
                r.getPaciente().getNombres() + " " + r.getPaciente().getApellidos(),
                r.getMedico().getId(),
                r.getMedico().getNombreCompleto(),
                r.getMedico().getEspecialidad().getNombre(),
                r.getServicio().getId(),
                r.getServicio().getNombre(),
                r.getServicio().getPrecio(),
                r.getFecha(),
                r.getHora(),
                r.getEstado(),
                r.getMotivo(),
                r.getCreadaEn());
    }
}
