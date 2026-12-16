package ar.edu.unrn.historiaclinica.service;

import ar.edu.unrn.historiaclinica.model.*;
import ar.edu.unrn.historiaclinica.repository.*;
import ar.edu.unrn.historiaclinica.web.Dtos.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;

@Service
public class PacienteService {
    private final PacienteRepository pacientes;
    private final ProfesionalService profesionales;
    private final PasswordEncoder encoder;
    private final Clock clock;

    public PacienteService(PacienteRepository pacientes, ProfesionalService profesionales,
                           PasswordEncoder encoder, Clock clock) {
        this.pacientes = pacientes;
        this.profesionales = profesionales;
        this.encoder = encoder;
        this.clock = clock;
    }

    /** Sin @Transactional a propósito: la unicidad del DNI la garantiza la base de datos. */
    public PacienteResponse alta(AltaPacienteRequest datos) {
        if (pacientes.findByDni(datos.dni()).isPresent()) {
            throw new DniDuplicadoException("Ya existe un paciente con DNI " + datos.dni());
        }
        return PacienteResponse.de(pacientes.save(
                new Paciente(datos.dni(), datos.nombre(), datos.apellido(), encoder.encode(datos.password()))));
    }

    public Paciente obtener(String id) {
        return pacientes.findById(id).orElseThrow(() -> new NoEncontradoException("No existe el paciente"));
    }

    public PaginaResponse<PacienteResponse> buscar(String texto, int pagina) {
        Page<PacienteResponse> resultado = pacientes
                .findByNombreContainingIgnoreCaseOrApellidoContainingIgnoreCaseOrDniContaining(
                        texto, texto, texto, PageRequest.of(pagina, 10, Sort.by("apellido", "nombre", "dni")))
                .map(PacienteResponse::de);
        return new PaginaResponse<>(resultado.getContent(), pagina, resultado.getTotalPages(),
                resultado.getTotalElements());
    }

    @Transactional
    public PacienteResponse agregarRestriccion(String pacienteId, String profesionalId, RestriccionRequest datos) {
        Paciente paciente = obtener(pacienteId);
        paciente.agregarRestriccion(new RestriccionMedica(datos.tipo(), datos.descripcion(), clock.instant(),
                profesionales.obtener(profesionalId)));
        return PacienteResponse.de(pacientes.save(paciente));
    }

    @Transactional
    public PacienteResponse cambiarInternacion(String pacienteId, boolean internado) {
        Paciente paciente = obtener(pacienteId);
        paciente.cambiarInternacion(internado);
        return PacienteResponse.de(pacientes.save(paciente));
    }
}
