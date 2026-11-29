package com.utp.saludbackend.repository;

import com.utp.saludbackend.entity.NombreRol;
import com.utp.saludbackend.entity.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {

    Optional<Rol> findByNombre(NombreRol nombre);
}