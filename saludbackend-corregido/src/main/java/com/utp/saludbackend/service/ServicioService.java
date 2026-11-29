package com.utp.saludbackend.service;

import com.utp.saludbackend.dto.ServicioRequest;
import com.utp.saludbackend.dto.ServicioResponse;
import com.utp.saludbackend.entity.Especialidad;
import com.utp.saludbackend.entity.Servicio;
import com.utp.saludbackend.exception.RecursoNoEncontradoException;
import com.utp.saludbackend.repository.EspecialidadRepository;
import com.utp.saludbackend.repository.ServicioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicioService {

    private final ServicioRepository servicioRepository;
    private final EspecialidadRepository especialidadRepository;

    public List<ServicioResponse> listar() {
        return servicioRepository.findAll().stream().map(this::aRespuesta).toList();
    }

    public List<ServicioResponse> listarActivos() {
        return servicioRepository.findByActivoTrue().stream().map(this::aRespuesta).toList();
    }

    public List<ServicioResponse> buscarPorNombre(String nombre) {
        return servicioRepository.buscarPorNombre(nombre).stream().map(this::aRespuesta).toList();
    }

    public ServicioResponse obtener(Long id) {
        return aRespuesta(buscarEntidad(id));
    }

    @Transactional
    public ServicioResponse crear(ServicioRequest request) {
        Servicio servicio = new Servicio();
        copiarDatos(servicio, request);
        servicio.setActivo(request.activo() == null || request.activo());
        return aRespuesta(servicioRepository.save(servicio));
    }

    @Transactional
    public ServicioResponse actualizar(Long id, ServicioRequest request) {
        Servicio servicio = buscarEntidad(id);
        copiarDatos(servicio, request);
        if (request.activo() != null) {
            servicio.setActivo(request.activo());
        }
        return aRespuesta(servicioRepository.save(servicio));
    }

    @Transactional
    public void eliminar(Long id) {
        Servicio servicio = buscarEntidad(id);
        servicio.setActivo(false);
        servicioRepository.save(servicio);
    }

    private Servicio buscarEntidad(Long id) {
        return servicioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado con id " + id));
    }

    private void copiarDatos(Servicio servicio, ServicioRequest request) {
        Especialidad especialidad = especialidadRepository.findById(request.especialidadId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Especialidad no encontrada con id " + request.especialidadId()));
        servicio.setNombre(request.nombre());
        servicio.setDescripcion(request.descripcion());
        servicio.setPrecio(request.precio());
        servicio.setDuracionMin(request.duracionMin());
        servicio.setEspecialidad(especialidad);
    }

    private ServicioResponse aRespuesta(Servicio s) {
        return new ServicioResponse(
                s.getId(),
                s.getNombre(),
                s.getDescripcion(),
                s.getPrecio(),
                s.getDuracionMin(),
                s.getEspecialidad().getId(),
                s.getEspecialidad().getNombre(),
                s.isActivo());
    }
}