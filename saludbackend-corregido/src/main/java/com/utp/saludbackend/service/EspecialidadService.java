package com.utp.saludbackend.service;

import com.utp.saludbackend.dto.EspecialidadRequest;
import com.utp.saludbackend.dto.EspecialidadResponse;
import com.utp.saludbackend.entity.Especialidad;
import com.utp.saludbackend.exception.RecursoDuplicadoException;
import com.utp.saludbackend.exception.RecursoNoEncontradoException;
import com.utp.saludbackend.repository.EspecialidadRepository;
import com.utp.saludbackend.repository.MedicoRepository;
import com.utp.saludbackend.repository.ServicioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EspecialidadService {

    private final EspecialidadRepository especialidadRepository;
    private final MedicoRepository medicoRepository;
    private final ServicioRepository servicioRepository;

    public List<EspecialidadResponse> listar() {
        return especialidadRepository.findAll().stream().map(this::aRespuesta).toList();
    }

    public EspecialidadResponse obtener(Long id) {
        return aRespuesta(buscarEntidad(id));
    }

    @Transactional
    public EspecialidadResponse crear(EspecialidadRequest request) {
        String nombre = request.nombre().trim();
        if (especialidadRepository.existsByNombre(nombre)) {
            throw new RecursoDuplicadoException("Ya existe una especialidad con ese nombre");
        }
        Especialidad especialidad = new Especialidad();
        especialidad.setNombre(nombre);
        return aRespuesta(especialidadRepository.save(especialidad));
    }

    @Transactional
    public EspecialidadResponse actualizar(Long id, EspecialidadRequest request) {
        Especialidad especialidad = buscarEntidad(id);
        String nombre = request.nombre().trim();
        if (especialidadRepository.existsByNombreAndIdNot(nombre, id)) {
            throw new RecursoDuplicadoException("Ya existe una especialidad con ese nombre");
        }
        especialidad.setNombre(nombre);
        return aRespuesta(especialidadRepository.save(especialidad));
    }

    @Transactional
    public void eliminar(Long id) {
        Especialidad especialidad = buscarEntidad(id);
        if (medicoRepository.existsByEspecialidadId(id) || servicioRepository.existsByEspecialidadId(id)) {
            throw new RecursoDuplicadoException(
                    "No se puede eliminar: la especialidad tiene médicos o servicios asociados");
        }
        especialidadRepository.delete(especialidad);
    }

    private Especialidad buscarEntidad(Long id) {
        return especialidadRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Especialidad no encontrada con id " + id));
    }

    private EspecialidadResponse aRespuesta(Especialidad e) {
        return new EspecialidadResponse(e.getId(), e.getNombre());
    }
}