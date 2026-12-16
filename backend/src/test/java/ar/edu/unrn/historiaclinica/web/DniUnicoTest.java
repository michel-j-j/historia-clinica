package ar.edu.unrn.historiaclinica.web;

import ar.edu.unrn.historiaclinica.TestBase;
import ar.edu.unrn.historiaclinica.service.PacienteService;
import ar.edu.unrn.historiaclinica.web.Dtos.AltaPacienteRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Requerimiento 5. */
class DniUnicoTest extends TestBase {
    @Autowired
    private PacienteService servicio;

    private ResultActions alta(String url, String cuerpo) throws Exception {
        return mvc.perform(post(url).cookie(sesionMedica).contentType(MediaType.APPLICATION_JSON).content(json(cuerpo)));
    }

    @Test
    void noHayDosPacientesConElMismoDni() throws Exception {
        String cuerpo = "{'dni':'32333444','nombre':'Ana','apellido':'Gómez','password':'12345678'}";
        alta("/api/pacientes", cuerpo).andExpect(status().isCreated());
        alta("/api/pacientes", cuerpo).andExpect(status().isConflict());
    }

    @Test
    void noHayDosProfesionalesConElMismoDni() throws Exception {
        String cuerpo = "{'dni':'22333444','nombre':'Eva','apellido':'Ruiz','matricula':'MP 9','password':'12345678'}";
        alta("/api/profesionales", cuerpo).andExpect(status().isCreated());
        alta("/api/profesionales", cuerpo).andExpect(status().isConflict());
    }

    @Test
    void dniConFormatoInvalidoSeRechaza() throws Exception {
        alta("/api/pacientes", "{'dni':'abc','nombre':'Ana','apellido':'Gómez','password':'12345678'}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void conAltasConcurrentesQuedaUnoSolo() throws Exception {
        Callable<Object> tarea = () -> servicio.alta(new AltaPacienteRequest("33444555", "Ana", "Gómez", "12345678"));
        ExecutorService pool = Executors.newFixedThreadPool(8);
        int exitos = 0;
        for (Future<Object> f : pool.invokeAll(List.of(tarea, tarea, tarea, tarea, tarea, tarea, tarea, tarea))) {
            try {
                f.get();
                exitos++;
            } catch (java.util.concurrent.ExecutionException e) {
                // las demás fallan por el chequeo previo o por el índice único
            }
        }
        pool.shutdown();
        assertEquals(1, exitos);
    }

    @Test
    void buscaPorNombreApellidoODni() throws Exception {
        mvc.perform(get("/api/pacientes?q=pér").cookie(sesionMedica))
                .andExpect(jsonPath("$.contenido[0].dni").value("30111222"));
        mvc.perform(get("/api/pacientes?q=3011").cookie(sesionMedica))
                .andExpect(jsonPath("$.total").value(1));
        mvc.perform(get("/api/pacientes?q=zzzz").cookie(sesionMedica))
                .andExpect(jsonPath("$.total").value(0));
    }
}
