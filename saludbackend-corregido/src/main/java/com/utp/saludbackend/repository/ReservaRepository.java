package com.utp.saludbackend.repository;

import com.utp.saludbackend.entity.EstadoReserva;
import com.utp.saludbackend.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByPacienteEmailOrderByFechaDescHoraDesc(String email);

    Optional<Reserva> findByIdAndPacienteEmail(Long id, String email);

    List<Reserva> findAllByOrderByFechaDescHoraDesc();

    List<Reserva> findByEstadoOrderByFechaDescHoraDesc(EstadoReserva estado);

    List<Reserva> findByEstadoAndFechaOrderByHoraAsc(EstadoReserva estado, LocalDate fecha);

    List<Reserva> findByMedicoIdAndFechaAndEstadoNot(Long medicoId, LocalDate fecha, EstadoReserva estado);

    boolean existsByMedicoIdAndFechaAndHoraAndEstadoNot(
            Long medicoId, LocalDate fecha, LocalTime hora, EstadoReserva estado);

    boolean existsByMedicoIdAndFechaAndHora(Long medicoId, LocalDate fecha, LocalTime hora);

    long countByEstado(EstadoReserva estado);

    long countByFechaAndEstadoNot(LocalDate fecha, EstadoReserva estado);

    List<Reserva> findByFechaBetweenOrderByFechaAsc(LocalDate desde, LocalDate hasta);

    List<Reserva> findTop5ByOrderByCreadaEnDesc();

    @Query("SELECT r FROM Reserva r WHERE r.fecha = :fecha ORDER BY r.hora")
    List<Reserva> buscarPorFecha(@Param("fecha") LocalDate fecha);
}
