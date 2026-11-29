package com.utp.saludbackend.repository;

import com.utp.saludbackend.entity.Medico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    List<Medico> findByActivoTrue();

    long countByActivoTrue();

    List<Medico> findByEspecialidadIdAndActivoTrue(Long especialidadId);

    boolean existsByColegiatura(String colegiatura);

    boolean existsByColegiaturaAndIdNot(String colegiatura, Long id);

    boolean existsByEspecialidadId(Long especialidadId);
}