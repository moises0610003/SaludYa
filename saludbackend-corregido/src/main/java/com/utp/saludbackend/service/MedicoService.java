package com.utp.saludbackend.service;

import com.utp.saludbackend.dto.MedicoRequest;
import com.utp.saludbackend.dto.MedicoResponse;
import com.utp.saludbackend.entity.Especialidad;
import com.utp.saludbackend.entity.Medico;
import com.utp.saludbackend.exception.RecursoDuplicadoException;
import com.utp.saludbackend.exception.RecursoNoEncontradoException;
import com.utp.saludbackend.repository.EspecialidadRepository;
import com.utp.saludbackend.repository.MedicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicoService {

    private final MedicoRepository medicoRepository;
    private final EspecialidadRepository especialidadRepository;

    public List<MedicoResponse> listar() {
        return medicoRepository.findAll().stream().map(this::aRespuesta).toList();
    }

    public List<MedicoResponse> listarActivos(Long especialidadId) {
        List<Medico> medicos = (especialidadId == null)
                ? medicoRepository.findByActivoTrue()
                : medicoRepository.findByEspecialidadIdAndActivoTrue(especialidadId);
        return medicos.stream().map(this::aRespuesta).toList();
    }

    public MedicoResponse obtener(Long id) {
        return aRespuesta(buscarEntidad(id));
    }

    @Transactional
    public MedicoResponse crear(MedicoRequest request) {
        String colegiatura = request.colegiatura().trim().toUpperCase();
        if (medicoRepository.existsByColegiatura(colegiatura)) {
            throw new RecursoDuplicadoException("Ya existe un médico con esa colegiatura");
        }
        Medico medico = new Medico();
        copiarDatos(medico, request, colegiatura);
        medico.setActivo(request.activo() == null || request.activo());
        return aRespuesta(medicoRepository.save(medico));
    }

    @Transactional
    public MedicoResponse actualizar(Long id, MedicoRequest request) {
        Medico medico = buscarEntidad(id);
        String colegiatura = request.colegiatura().trim().toUpperCase();
        if (medicoRepository.existsByColegiaturaAndIdNot(colegiatura, id)) {
            throw new RecursoDuplicadoException("Ya existe un médico con esa colegiatura");
        }
        copiarDatos(medico, request, colegiatura);
        if (request.activo() != null) {
            medico.setActivo(request.activo());
        }
        return aRespuesta(medicoRepository.save(medico));
    }

    @Transactional
    public void eliminar(Long id) {
        Medico medico = buscarEntidad(id);
        medico.setActivo(false);
        medicoRepository.save(medico);
    }

    private Medico buscarEntidad(Long id) {
        return medicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Médico no encontrado con id " + id));
    }

    private void copiarDatos(Medico medico, MedicoRequest request, String colegiatura) {
        Especialidad especialidad = especialidadRepository.findById(request.especialidadId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Especialidad no encontrada con id " + request.especialidadId()));
        medico.setNombreCompleto(request.nombreCompleto().trim());
        medico.setColegiatura(colegiatura);
        medico.setEspecialidad(especialidad);
    }

    private MedicoResponse aRespuesta(Medico m) {
        return new MedicoResponse(
                m.getId(),
                m.getNombreCompleto(),
                m.getColegiatura(),
                m.getEspecialidad().getId(),
                m.getEspecialidad().getNombre(),
                m.isActivo());
    }
}