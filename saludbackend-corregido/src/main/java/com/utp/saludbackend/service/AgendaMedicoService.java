package com.utp.saludbackend.service;

import com.utp.saludbackend.dto.AgendaMedicoResponse;
import com.utp.saludbackend.dto.HorarioMedicoRequest;
import com.utp.saludbackend.dto.HorarioMedicoResponse;
import com.utp.saludbackend.entity.HorarioMedico;
import com.utp.saludbackend.entity.Medico;
import com.utp.saludbackend.exception.RecursoNoEncontradoException;
import com.utp.saludbackend.exception.ReglaNegocioException;
import com.utp.saludbackend.repository.HorarioMedicoRepository;
import com.utp.saludbackend.repository.MedicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AgendaMedicoService {

    private static final LocalTime INICIO_MINIMO = LocalTime.of(8, 0);
    private static final LocalTime FIN_MAXIMO = LocalTime.of(18, 0);

    private final MedicoRepository medicoRepository;
    private final HorarioMedicoRepository horarioRepository;

    @Transactional(readOnly = true)
    public AgendaMedicoResponse obtener(Long medicoId) {
        Medico medico = buscarMedico(medicoId);
        List<HorarioMedicoResponse> horarios = horarioRepository.findByMedicoIdOrderByDiaSemanaAsc(medicoId)
                .stream()
                .map(h -> new HorarioMedicoResponse(h.getDiaSemana(), h.getHoraInicio(), h.getHoraFin()))
                .toList();
        return new AgendaMedicoResponse(medico.isHorarioConfigurado(), horarios);
    }

    @Transactional
    public AgendaMedicoResponse reemplazar(Long medicoId, List<HorarioMedicoRequest> requests) {
        Medico medico = buscarMedico(medicoId);
        Set<Integer> dias = new HashSet<>();
        for (HorarioMedicoRequest request : requests) {
            if (!dias.add(request.diaSemana())) {
                throw new ReglaNegocioException("Solo se permite un horario por día de la semana");
            }
            validar(request);
        }

        horarioRepository.deleteByMedicoId(medicoId);
        // Fuerza el DELETE antes de insertar la nueva agenda. Así una edición no
        // choca con la restricción única medico_id + dia_semana.
        horarioRepository.flush();
        List<HorarioMedico> horarios = requests.stream().map(request -> {
            HorarioMedico horario = new HorarioMedico();
            horario.setMedico(medico);
            horario.setDiaSemana(request.diaSemana());
            horario.setHoraInicio(request.horaInicio());
            horario.setHoraFin(request.horaFin());
            return horario;
        }).toList();
        horarioRepository.saveAll(horarios);
        medico.setHorarioConfigurado(true);
        medicoRepository.save(medico);
        return obtener(medicoId);
    }

    private void validar(HorarioMedicoRequest request) {
        LocalTime inicio = request.horaInicio();
        LocalTime fin = request.horaFin();
        if (!inicio.isBefore(fin)) {
            throw new ReglaNegocioException("La hora de inicio debe ser anterior a la hora de fin");
        }
        if (inicio.isBefore(INICIO_MINIMO) || fin.isAfter(FIN_MAXIMO)) {
            throw new ReglaNegocioException("La atención debe estar entre las 08:00 y las 18:00");
        }
        if (inicio.getMinute() % 30 != 0 || fin.getMinute() % 30 != 0
                || inicio.getSecond() != 0 || fin.getSecond() != 0) {
            throw new ReglaNegocioException("Los horarios deben estar en bloques de 30 minutos");
        }
    }

    private Medico buscarMedico(Long medicoId) {
        return medicoRepository.findById(medicoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Médico no encontrado con id " + medicoId));
    }
}
