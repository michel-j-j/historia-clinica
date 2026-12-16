package ar.edu.unrn.historiaclinica.config;

import ar.edu.unrn.historiaclinica.model.*;
import ar.edu.unrn.historiaclinica.repository.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.Clock;

/** Usuarios de ejemplo para la defensa. Solo corre con el perfil demo. */
@Component
@ConditionalOnProperty(name = "app.demo", havingValue = "true")
public class DatosDemo implements ApplicationRunner {
    private final ProfesionalRepository profesionales;
    private final PacienteRepository pacientes;
    private final EvolucionRepository evoluciones;
    private final PasswordEncoder encoder;
    private final Clock clock;

    public DatosDemo(ProfesionalRepository profesionales, PacienteRepository pacientes,
                     EvolucionRepository evoluciones, PasswordEncoder encoder, Clock clock) {
        this.profesionales = profesionales;
        this.pacientes = pacientes;
        this.evoluciones = evoluciones;
        this.encoder = encoder;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (profesionales.findByDni("20000000").isPresent()) {
            return;
        }
        Profesional medica = profesionales.save(
                new Profesional("20000000", "Laura", "Fernández", "MP 1234", encoder.encode("demo1234")));
        Paciente paciente = new Paciente("30000000", "Juan", "Pérez", encoder.encode("demo1234"));
        paciente.agregarRestriccion(new RestriccionMedica("ALERGIA", "Penicilina", clock.instant(), medica));
        paciente.actualizarPeso(78.5);
        paciente.cambiarInternacion(true);
        paciente = pacientes.save(paciente);
        evoluciones.save(new Evolucion(paciente, medica, "Ingreso. Paciente estable.", 78.5, clock.instant()));
    }
}
