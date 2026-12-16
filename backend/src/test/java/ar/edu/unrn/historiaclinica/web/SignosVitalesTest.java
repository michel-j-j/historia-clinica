package ar.edu.unrn.historiaclinica.web;

import ar.edu.unrn.historiaclinica.TestBase;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Requerimiento 10. */
class SignosVitalesTest extends TestBase {
    private void internar() throws Exception {
        mvc.perform(put("/api/pacientes/" + paciente.getId() + "/internacion").cookie(sesionMedica)
                        .contentType(MediaType.APPLICATION_JSON).content(json("{'internado':true}")))
                .andExpect(status().isOk());
    }

    private ResultActions registrar(int fc) throws Exception {
        return mvc.perform(post("/api/pacientes/" + paciente.getId() + "/signos").cookie(sesionMedica)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json("{'frecuenciaCardiaca':" + fc + ",'presionSistolica':120,'presionDiastolica':80,"
                        + "'saturacion':98,'temperatura':36.6}")));
    }

    @Test
    void unClienteSuscriptoRecibeLaMedicion() throws Exception {
        internar();
        MvcResult stream = mvc.perform(get("/api/internados/stream").cookie(sesionMedica))
                .andExpect(request().asyncStarted()).andReturn();
        registrar(91).andExpect(status().isCreated());
        String recibido = stream.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertTrue(recibido.contains("\"frecuenciaCardiaca\":91"), recibido);
    }

    @Test
    void listaInternadosConSuUltimaMedicion() throws Exception {
        internar();
        mvc.perform(get("/api/internados").cookie(sesionMedica))
                .andExpect(jsonPath("$[0].dni").value("30111222"))
                .andExpect(jsonPath("$[0].ultimo").doesNotExist());
        registrar(70).andExpect(status().isCreated());
        reloj.fijar(reloj.instant().plusSeconds(5));
        registrar(88).andExpect(status().isCreated());
        mvc.perform(get("/api/internados").cookie(sesionMedica))
                .andExpect(jsonPath("$[0].ultimo.frecuenciaCardiaca").value(88));
    }

    @Test
    void noSeRegistranSignosDeAlguienNoInternado() throws Exception {
        registrar(70).andExpect(status().isBadRequest());
    }

    @Test
    void unPacienteNoVeLosInternados() throws Exception {
        mvc.perform(get("/api/internados").cookie(sesionPaciente)).andExpect(status().isForbidden());
    }
}
