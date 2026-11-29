package com.utp.saludbackend.repository;

import com.utp.saludbackend.entity.HorarioMedico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HorarioMedicoRepository extends JpaRepository<HorarioMedico, Long> {

    List<HorarioMedico> findByMedicoIdOrderByDiaSemanaAsc(Long medicoId);

    List<HorarioMedico> findByMedicoIdAndDiaSemana(Long medicoId, int diaSemana);

    void deleteByMedicoId(Long medicoId);
}
