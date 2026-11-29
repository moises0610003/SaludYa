package com.utp.saludbackend.service;

import com.utp.saludbackend.dto.AuthResponse;
import com.utp.saludbackend.dto.LoginRequest;
import com.utp.saludbackend.dto.RegistroRequest;
import com.utp.saludbackend.entity.NombreRol;
import com.utp.saludbackend.entity.Rol;
import com.utp.saludbackend.entity.Usuario;
import com.utp.saludbackend.exception.RecursoDuplicadoException;
import com.utp.saludbackend.exception.RecursoNoEncontradoException;
import com.utp.saludbackend.repository.RolRepository;
import com.utp.saludbackend.repository.UsuarioRepository;
import com.utp.saludbackend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        String email = request.email().trim().toLowerCase();

        if (usuarioRepository.existsByEmail(email)) {
            throw new RecursoDuplicadoException("Ya existe una cuenta con ese correo");
        }
        if (usuarioRepository.existsByDni(request.dni())) {
            throw new RecursoDuplicadoException("Ya existe una cuenta con ese DNI");
        }

        Rol rolPaciente = rolRepository.findByNombre(NombreRol.PACIENTE)
                .orElseThrow(() -> new RecursoNoEncontradoException("El rol PACIENTE no está configurado"));

        Usuario usuario = new Usuario();
        usuario.setNombres(request.nombres().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setDni(request.dni());
        usuario.setTelefono(request.telefono());
        usuario.setFechaNacimiento(request.fechaNacimiento());
        usuario.setRol(rolPaciente);
        usuarioRepository.save(usuario);

        return construirRespuesta(usuario);
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.password()));

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        return construirRespuesta(usuario);
    }

    private AuthResponse construirRespuesta(Usuario usuario) {
        String rol = usuario.getRol().getNombre().name();
        String token = jwtUtil.createToken(usuario.getEmail(), List.of(rol));
        return new AuthResponse(token, "Bearer", usuario.getId(), usuario.getNombres(),
                usuario.getApellidos(), usuario.getEmail(), rol);
    }
}