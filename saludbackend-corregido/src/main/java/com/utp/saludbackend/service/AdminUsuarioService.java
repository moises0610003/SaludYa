package com.utp.saludbackend.service;

import com.utp.saludbackend.dto.UsuarioResponse;
import com.utp.saludbackend.entity.NombreRol;
import com.utp.saludbackend.entity.Usuario;
import com.utp.saludbackend.exception.RecursoNoEncontradoException;
import com.utp.saludbackend.exception.ReglaNegocioException;
import com.utp.saludbackend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor 
public class AdminUsuarioService {

    private final UsuarioRepository usuarioRepository;

    public List<UsuarioResponse> listar(NombreRol rol, String texto) {
        List<Usuario> usuarios = (texto == null || texto.isBlank())
                ? usuarioRepository.findAllByOrderByApellidosAscNombresAsc()
                : usuarioRepository.buscar(texto.trim());

        return usuarios.stream()
                .filter(u -> rol == null || u.getRol().getNombre() == rol)
                .map(this::aRespuesta)
                .toList();
    }

    public UsuarioResponse obtener(Long id) {
        return aRespuesta(buscarEntidad(id));
    }

    @Transactional
    public UsuarioResponse cambiarActivo(Long id, boolean activo, String emailActual) {
        Usuario usuario = buscarEntidad(id);
        if (!activo && usuario.getEmail().equalsIgnoreCase(emailActual)) {
            throw new ReglaNegocioException("No puedes desactivar tu propia cuenta");
        }
        usuario.setActivo(activo);
        return aRespuesta(usuarioRepository.save(usuario));
    }

    private Usuario buscarEntidad(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id " + id));
    }

    private UsuarioResponse aRespuesta(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getNombres(),
                u.getApellidos(),
                u.getEmail(),
                u.getDni(),
                u.getTelefono(),
                u.getFechaNacimiento(),
                u.getRol().getNombre().name(),
                u.isActivo(),
                u.getCreadoEn());
    }
}