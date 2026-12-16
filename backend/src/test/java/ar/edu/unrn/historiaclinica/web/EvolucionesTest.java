package ar.edu.unrn.historiaclinica.web;

import ar.edu.unrn.historiaclinica.TestBase;
import ar.edu.unrn.historiaclinica.model.Evolucion;
import ar.edu.unrn.historiaclinica.model.Profesional;
import ar.edu.unrn.historiaclinica.model.Rol;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Requerimientos 6 y 7. */
class EvolucionesTest extends TestBase {
    private final Instant inicio = Instant.parse("2026-12-15T10:00:00Z");

    private ResultActions crear(String cuerpo) throws Exception {
        return mvc.perform(post("/api/pacientes/" + paciente.getId() + "/evoluciones").cookie(sesionMedica)
                .contentType(MediaType.APPLICATION_JSON).content(json(cuerpo)));
    }

    private ResultActions editar(String id, double peso) throws Exception {
        return mvc.perform(put("/api/evoluciones/" + id).cookie(sesionMedica)
                .contentType(MediaType.APPLICATION_JSON).content(json("{'texto':'Editada','peso':" + peso + "}")));
    }

    private Evolucion existente(Instant cuando) {
        return evoluciones.save(new Evolucion(paciente, medica, "Original", 70, cuando));
    }

    private double pesoDelPaciente() {
        return pacientes.findById(paciente.getId()).orElseThrow().getPeso();
    }

    @Test
    void sinPesoSeRechaza() throws Exception {
        crear("{'texto':'Control'}").andExpect(status().isBadRequest());
        assertEquals(0, evoluciones.count());
    }

    @Test
    void conPesoFueraDeRangoSeRechaza() throws Exception {
        crear("{'texto':'Control','peso':-5}").andExpect(status().isBadRequest());
    }

    @Test
    void conPesoActualizaElPesoDelPaciente() throws Exception {
        crear("{'texto':'Control','peso':74.2}").andExpect(status().isCreated());
        assertEquals(74.2, pesoDelPaciente());
    }

    @Test
    void sePuedeEditarALos29Minutos() throws Exception {
        String id = existente(inicio).getId();
        reloj.fijar(inicio.plusSeconds(29 * 60));
        editar(id, 71).andExpect(status().isOk()).andExpect(jsonPath("$.texto").value("Editada"));
        assertEquals(71, pesoDelPaciente());
    }

    @Test
    void noSePuedeEditarPasadosLos30Minutos() throws Exception {
        String id = existente(inicio).getId();
        reloj.fijar(inicio.plusSeconds(30 * 60 + 1));
        editar(id, 71).andExpect(status().isBadRequest());
        assertEquals("Original", evoluciones.findById(id).orElseThrow().getTexto());
    }

    @Test
    void editarUnaEvolucionViejaNoPisaElPesoActual() throws Exception {
        String vieja = existente(inicio).getId();
        reloj.fijar(inicio.plusSeconds(600));
        crear("{'texto':'Más nueva','peso':80}").andExpect(status().isCreated());
        editar(vieja, 65).andExpect(status().isOk());
        assertEquals(80, pesoDelPaciente());
    }

    @Test
    void otroProfesionalNoPuedeEditarla() throws Exception {
        Profesional otra = profesionales.save(new Profesional("21222333", "Eva", "Ruiz", "MP 2", encoder.encode(PASSWORD)));
        String id = evoluciones.save(new Evolucion(paciente, otra, "De otra", 70, inicio)).getId();
        editar(id, 71).andExpect(status().isForbidden());
    }

    @Test
    void editarUnaInexistenteDa404() throws Exception {
        editar("no-existe", 70).andExpect(status().isNotFound());
    }

    @Test
    void sePaginanDeADiezDeLaMasNuevaALaMasVieja() throws Exception {
        for (int i = 0; i < 12; i++) {
            evoluciones.save(new Evolucion(paciente, medica, "Evolución " + i, 70, inicio.plusSeconds(i)));
        }
        mvc.perform(get("/api/mi/evoluciones").cookie(sesionPaciente))
                .andExpect(jsonPath("$.contenido.length()").value(10))
                .andExpect(jsonPath("$.contenido[0].texto").value("Evolución 11"))
                .andExpect(jsonPath("$.totalPaginas").value(2));
        mvc.perform(get("/api/pacientes/" + paciente.getId() + "/evoluciones?pagina=1").cookie(sesionMedica))
                .andExpect(jsonPath("$.contenido.length()").value(2));
    }
}
