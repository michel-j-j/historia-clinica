package ar.edu.unrn.historiaclinica.service;

import ar.edu.unrn.historiaclinica.model.*;
import ar.edu.unrn.historiaclinica.repository.*;
import ar.edu.unrn.historiaclinica.web.Dtos.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final PacienteRepository pacientes;
    private final ProfesionalRepository profesionales;
    private final PasswordEncoder encoder;

    public AuthService(PacienteRepository pacientes, ProfesionalRepository profesionales, PasswordEncoder encoder) {
        this.pacientes = pacientes;
        this.profesionales = profesionales;
        this.encoder = encoder;
    }

    public SesionResponse autenticar(LoginRequest datos) {
        if (datos.rol() == Rol.PROFESIONAL) {
            return profesionales.findByDni(datos.dni())
                    .filter(p -> encoder.matches(datos.password(), p.getPasswordHash()))
                    .map(p -> new SesionResponse(p.getId(), p.getNombreCompleto(), Rol.PROFESIONAL))
                    .orElseThrow(AuthService::invalido);
        }
        return pacientes.findByDni(datos.dni())
                .filter(p -> encoder.matches(datos.password(), p.getPasswordHash()))
                .map(p -> new SesionResponse(p.getId(), p.getNombre() + " " + p.getApellido(), Rol.PACIENTE))
                .orElseThrow(AuthService::invalido);
    }

    private static BadCredentialsException invalido() {
        return new BadCredentialsException("DNI o contraseña incorrectos");
    }
}
