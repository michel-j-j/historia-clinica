package ar.edu.unrn.historiaclinica.service;

import ar.edu.unrn.historiaclinica.model.*;
import ar.edu.unrn.historiaclinica.repository.*;
import ar.edu.unrn.historiaclinica.web.Dtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;

@Service
public class EvolucionService {
    private final EvolucionRepository evoluciones;
    private final PacienteRepository pacientes;
    private final PacienteService pacienteService;
    private final ProfesionalService profesionales;
    private final Clock clock;

    public EvolucionService(EvolucionRepository evoluciones, PacienteRepository pacientes,
                            PacienteService pacienteService, ProfesionalService profesionales, Clock clock) {
        this.evoluciones = evoluciones;
        this.pacientes = pacientes;
        this.pacienteService = pacienteService;
        this.profesionales = profesionales;
        this.clock = clock;
    }

    /** La evolución y el peso del paciente se guardan en la misma transacción. */
    @Transactional
    public EvolucionResponse crear(String pacienteId, String profesionalId, EvolucionRequest datos) {
        Paciente paciente = pacienteService.obtener(pacienteId);
        Evolucion evolucion = evoluciones.save(new Evolucion(paciente, profesionales.obtener(profesionalId),
                datos.texto(), datos.peso(), clock.instant()));
        paciente.actualizarPeso(datos.peso());
        pacientes.save(paciente);
        return EvolucionResponse.de(evolucion);
    }

    @Transactional
    public EvolucionResponse editar(String evolucionId, String profesionalId, EvolucionRequest datos) {
        Evolucion evolucion = evoluciones.findById(evolucionId)
                .orElseThrow(() -> new NoEncontradoException("No existe la evolución"));
        evolucion.editar(profesionalId, datos.texto(), datos.peso(), clock.instant());
        evolucion = evoluciones.save(evolucion);
        Paciente paciente = evolucion.getPaciente();
        String ultima = evoluciones.findFirstByPacienteOrderByCreadaEnDesc(paciente).orElseThrow().getId();
        if (ultima.equals(evolucionId)) {
            paciente.actualizarPeso(datos.peso());
            pacientes.save(paciente);
        }
        return EvolucionResponse.de(evolucion);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<EvolucionResponse> listar(String pacienteId, int pagina) {
        Page<EvolucionResponse> resultado = evoluciones
                .findByPaciente(pacienteService.obtener(pacienteId),
                        PageRequest.of(pagina, 10, Sort.by(Sort.Direction.DESC, "creadaEn")))
                .map(EvolucionResponse::de);
        return new PaginaResponse<>(resultado.getContent(), pagina, resultado.getTotalPages(),
                resultado.getTotalElements());
    }
}
