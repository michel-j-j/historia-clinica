package ar.edu.unrn.historiaclinica.service;

import ar.edu.unrn.historiaclinica.model.*;
import ar.edu.unrn.historiaclinica.repository.ProfesionalRepository;
import ar.edu.unrn.historiaclinica.web.Dtos.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ProfesionalService {
    private final ProfesionalRepository profesionales;
    private final PasswordEncoder encoder;

    public ProfesionalService(ProfesionalRepository profesionales, PasswordEncoder encoder) {
        this.profesionales = profesionales;
        this.encoder = encoder;
    }

    public ProfesionalResponse alta(AltaProfesionalRequest datos) {
        if (profesionales.findByDni(datos.dni()).isPresent()) {
            throw new DniDuplicadoException("Ya existe un profesional con DNI " + datos.dni());
        }
        return ProfesionalResponse.de(profesionales.save(new Profesional(datos.dni(), datos.nombre(),
                datos.apellido(), datos.matricula(), encoder.encode(datos.password()))));
    }

    public Profesional obtener(String id) {
        return profesionales.findById(id).orElseThrow(() -> new NoEncontradoException("No existe el profesional"));
    }
}
