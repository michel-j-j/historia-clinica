package ar.edu.unrn.historiaclinica.security;

import ar.edu.unrn.historiaclinica.TestBase;
import ar.edu.unrn.historiaclinica.model.Rol;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Requerimiento 8. */
class AutenticacionYRolesTest extends TestBase {
    @Test
    void elLoginDevuelveUnaCookieHttpOnly() {
        assertNotNull(sesionMedica);
        assertTrue(sesionMedica.isHttpOnly());
    }

    @Test
    void passwordIncorrectaDa401() throws Exception {
        for (Rol rol : Rol.values()) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content(json("{'dni':'20111222','password':'mala','rol':'" + rol + "'}")))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'dni':'30111222','password':'mala','rol':'PACIENTE'}")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sinTokenDa401() throws Exception {
        mvc.perform(get("/api/pacientes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/mi/evoluciones")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenAdulteradoDa401() throws Exception {
        mvc.perform(get("/api/pacientes").cookie(new Cookie("sesion", "cualquier-cosa")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenVencidoDa401() throws Exception {
        reloj.fijar(Instant.parse("2026-12-16T10:00:00Z"));
        mvc.perform(get("/api/pacientes").cookie(sesionMedica)).andExpect(status().isUnauthorized());
    }

    @Test
    void unPacienteNoEntraALosEndpointsDeProfesional() throws Exception {
        mvc.perform(get("/api/pacientes").cookie(sesionPaciente)).andExpect(status().isForbidden());
    }

    @Test
    void unProfesionalNoEntraALosEndpointsDePaciente() throws Exception {
        mvc.perform(get("/api/mi/evoluciones").cookie(sesionMedica)).andExpect(status().isForbidden());
    }

    @Test
    void meDevuelveLaSesionActual() throws Exception {
        mvc.perform(get("/api/auth/me").cookie(sesionMedica))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("PROFESIONAL"))
                .andExpect(jsonPath("$.nombre").value("Laura Fernández"));
    }

    @Test
    void logoutBorraLaCookie() throws Exception {
        mvc.perform(post("/api/auth/logout"))
                .andExpect(status().isNoContent())
                .andExpect(cookie().maxAge("sesion", 0));
    }

    @Test
    void noHayUsuariosPorDefectoDeSpring() {
        assertThrows(org.springframework.security.core.userdetails.UsernameNotFoundException.class,
                () -> new SecurityConfig().sinUsuariosPorDefecto().loadUserByUsername("user"));
    }
}
