package com.utp.saludbackend.repository;

import com.utp.saludbackend.entity.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    List<Servicio> findByActivoTrue();

    long countByActivoTrue();

    boolean existsByNombre(String nombre);

    boolean existsByEspecialidadId(Long especialidadId);

    @Query("SELECT s FROM Servicio s WHERE LOWER(s.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))")
    List<Servicio> buscarPorNombre(@Param("nombre") String nombre);
}
