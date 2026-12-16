package ar.edu.unrn.historiaclinica.service;

import ar.edu.unrn.historiaclinica.model.Prescripcion;
import ar.edu.unrn.historiaclinica.repository.PrescripcionRepository;
import ar.edu.unrn.historiaclinica.web.Dtos.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.List;

@Service
public class PrescripcionService {
    private final PrescripcionRepository prescripciones;
    private final PacienteService pacientes;
    private final ProfesionalService profesionales;
    private final Clock clock;

    public PrescripcionService(PrescripcionRepository prescripciones, PacienteService pacientes,
                               ProfesionalService profesionales, Clock clock) {
        this.prescripciones = prescripciones;
        this.pacientes = pacientes;
        this.profesionales = profesionales;
        this.clock = clock;
    }

    @Transactional
    public PrescripcionResponse prescribir(String pacienteId, String profesionalId, PrescripcionRequest d) {
        return PrescripcionResponse.de(prescripciones.save(new Prescripcion(pacientes.obtener(pacienteId),
                profesionales.obtener(profesionalId), d.medicamento(), d.dosis(), d.unidad(), d.frecuencia(),
                d.indicacion(), clock.instant())));
    }

    @Transactional(readOnly = true)
    public List<PrescripcionResponse> listar(String pacienteId) {
        return prescripciones.findByPacienteOrderByFechaDesc(pacientes.obtener(pacienteId)).stream()
                .map(PrescripcionResponse::de).toList();
    }
}
