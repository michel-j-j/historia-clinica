package ar.edu.unrn.historiaclinica;

import ar.edu.unrn.historiaclinica.model.*;
import ar.edu.unrn.historiaclinica.repository.*;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** Base de los tests de integración. Es igual en las dos ramas: no sabe qué base de datos hay abajo. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestBase.RelojDeTest.class)
public abstract class TestBase {
    public static class RelojMovible extends Clock {
        private Instant ahora;

        public void fijar(Instant instante) {
            ahora = instante;
        }

        @Override
        public Instant instant() {
            return ahora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }

    @TestConfiguration
    public static class RelojDeTest {
        @Bean
        @Primary
        public RelojMovible relojMovible() {
            RelojMovible reloj = new RelojMovible();
            reloj.fijar(Instant.parse("2026-12-15T10:00:00Z"));
            return reloj;
        }
    }

    protected static final String PASSWORD = "secreta123";

    @Autowired protected MockMvc mvc;
    @Autowired protected RelojMovible reloj;
    @Autowired protected PacienteRepository pacientes;
    @Autowired protected ProfesionalRepository profesionales;
    @Autowired protected EvolucionRepository evoluciones;
    @Autowired protected EstudioLaboratorioRepository laboratorios;
    @Autowired protected ImagenRepository imagenes;
    @Autowired protected PrescripcionRepository prescripciones;
    @Autowired protected SignoVitalRepository signos;
    @Autowired protected PasswordEncoder encoder;

    protected Profesional medica;
    protected Paciente paciente;
    protected Cookie sesionMedica;
    protected Cookie sesionPaciente;

    @BeforeEach
    void prepararDatos() throws Exception {
        reloj.fijar(Instant.parse("2026-12-15T10:00:00Z"));
        signos.deleteAll();
        prescripciones.deleteAll();
        imagenes.deleteAll();
        laboratorios.deleteAll();
        evoluciones.deleteAll();
        pacientes.deleteAll();
        profesionales.deleteAll();
        medica = profesionales.save(new Profesional("20111222", "Laura", "Fernández", "MP 1", encoder.encode(PASSWORD)));
        paciente = pacientes.save(new Paciente("30111222", "Juan", "Pérez", encoder.encode(PASSWORD)));
        sesionMedica = login("20111222", Rol.PROFESIONAL);
        sesionPaciente = login("30111222", Rol.PACIENTE);
    }

    protected Cookie login(String dni, Rol rol) throws Exception {
        return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'dni':'" + dni + "','password':'" + PASSWORD + "','rol':'" + rol + "'}")))
                .andReturn().getResponse().getCookie("sesion");
    }

    protected static String json(String conComillasSimples) {
        return conComillasSimples.replace('\'', '"');
    }
}
