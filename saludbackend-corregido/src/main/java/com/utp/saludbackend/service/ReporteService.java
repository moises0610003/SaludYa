package com.utp.saludbackend.service;

import com.utp.saludbackend.dto.DashboardAdminResponse;
import com.utp.saludbackend.dto.ReporteResponse;
import com.utp.saludbackend.entity.EstadoReserva;
import com.utp.saludbackend.entity.NombreRol;
import com.utp.saludbackend.entity.Reserva;
import com.utp.saludbackend.exception.ReglaNegocioException;
import com.utp.saludbackend.repository.MedicoRepository;
import com.utp.saludbackend.repository.ReservaRepository;
import com.utp.saludbackend.repository.ServicioRepository;
import com.utp.saludbackend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ServicioRepository servicioRepository;
    private final MedicoRepository medicoRepository;
    private final ReservaService reservaService;

    public DashboardAdminResponse dashboard() {
        LocalDate hoy = LocalDate.now();

        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (EstadoReserva estado : EstadoReserva.values()) {
            porEstado.put(estado.name(), reservaRepository.countByEstado(estado));
        }

        YearMonth mesActual = YearMonth.from(hoy);
        YearMonth primerMes = mesActual.minusMonths(5);
        List<Reserva> recientes = reservaRepository.findByFechaBetweenOrderByFechaAsc(
                primerMes.atDay(1), mesActual.atEndOfMonth());

        Map<YearMonth, Long> conteo = recientes.stream()
                .filter(r -> r.getEstado() != EstadoReserva.CANCELADA)
                .collect(Collectors.groupingBy(r -> YearMonth.from(r.getFecha()), Collectors.counting()));

        List<DashboardAdminResponse.ReservasPorMes> porMes = new ArrayList<>();
        for (YearMonth m = primerMes; !m.isAfter(mesActual); m = m.plusMonths(1)) {
            porMes.add(new DashboardAdminResponse.ReservasPorMes(m.toString(), conteo.getOrDefault(m, 0L)));
        }

        return new DashboardAdminResponse(
                reservaRepository.countByFechaAndEstadoNot(hoy, EstadoReserva.CANCELADA),
                reservaRepository.countByEstado(EstadoReserva.PENDIENTE),
                usuarioRepository.countByRolNombre(NombreRol.PACIENTE),
                servicioRepository.countByActivoTrue(),
                medicoRepository.countByActivoTrue(),
                porEstado,
                porMes,
                reservaService.ultimas());
    }

    public ReporteResponse reporte(LocalDate desde, LocalDate hasta) {
        LocalDate inicio = (desde != null) ? desde : LocalDate.now().withDayOfMonth(1);
        LocalDate fin = (hasta != null) ? hasta : LocalDate.now();
        if (fin.isBefore(inicio)) {
            throw new ReglaNegocioException("La fecha final no puede ser anterior a la inicial");
        }

        List<Reserva> reservas = reservaRepository.findByFechaBetweenOrderByFechaAsc(inicio, fin);

        Map<String, Long> porEstado = new LinkedHashMap<>();
        for (EstadoReserva estado : EstadoReserva.values()) {
            porEstado.put(estado.name(), 0L);
        }
        for (Reserva r : reservas) {
            porEstado.merge(r.getEstado().name(), 1L, Long::sum);
        }

        BigDecimal ingresos = reservas.stream()
                .filter(r -> r.getEstado() == EstadoReserva.ATENDIDA)
                .map(r -> r.getServicio().getPrecio())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ReporteResponse(
                inicio,
                fin,
                reservas.size(),
                porEstado,
                contar(reservas, r -> r.getMedico().getNombreCompleto()),
                contar(reservas, r -> r.getServicio().getNombre()),
                ingresos);
    }

    private List<ReporteResponse.ConteoItem> contar(List<Reserva> reservas, Function<Reserva, String> clave) {
        return reservas.stream()
                .filter(r -> r.getEstado() != EstadoReserva.CANCELADA)
                .collect(Collectors.groupingBy(clave, Collectors.counting()))
                .entrySet().stream()
                .map(e -> new ReporteResponse.ConteoItem(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingLong(ReporteResponse.ConteoItem::total).reversed())
                .toList();
    }
}
