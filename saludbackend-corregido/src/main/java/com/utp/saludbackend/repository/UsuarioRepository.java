package com.utp.saludbackend.repository;

import com.utp.saludbackend.entity.NombreRol;
import com.utp.saludbackend.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByDni(String dni);

    long countByRolNombre(NombreRol nombre);

    List<Usuario> findAllByOrderByApellidosAscNombresAsc();

    @Query("SELECT u FROM Usuario u WHERE LOWER(u.nombres) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(u.apellidos) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR LOWER(u.email) LIKE LOWER(CONCAT('%', :texto, '%')) "
            + "OR u.dni LIKE CONCAT('%', :texto, '%') "
            + "ORDER BY u.apellidos, u.nombres")
    List<Usuario> buscar(@Param("texto") String texto);
}