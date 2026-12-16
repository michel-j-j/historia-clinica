package ar.edu.unrn.historiaclinica.web;

import ar.edu.unrn.historiaclinica.TestBase;
import ar.edu.unrn.historiaclinica.model.Paciente;
import ar.edu.unrn.historiaclinica.model.Rol;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Requerimientos 1, 2, 3 y 4. */
class HistoriaClinicaTest extends TestBase {
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10};

    private String base() {
        return "/api/pacientes/" + paciente.getId();
    }

    private ResultActions postJson(String url, String cuerpo) throws Exception {
        return mvc.perform(post(url).cookie(sesionMedica).contentType(MediaType.APPLICATION_JSON).content(json(cuerpo)));
    }

    private String subirImagen() throws Exception {
        mvc.perform(multipart(base() + "/imagenes")
                        .file(new MockMultipartFile("archivo", "rx.png", "image/png", PNG))
                        .param("descripcion", "Radiografía").cookie(sesionMedica))
                .andExpect(status().isCreated());
        return imagenes.findAll().get(0).getId();
    }

    @Test
    void elPacienteVeSusEvolucionesConElProfesionalQueLasCargo() throws Exception {
        postJson(base() + "/evoluciones", "{'texto':'Control','peso':72.5}").andExpect(status().isCreated());
        mvc.perform(get("/api/mi/evoluciones").cookie(sesionPaciente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido[0].texto").value("Control"))
                .andExpect(jsonPath("$.contenido[0].profesional").value("Laura Fernández"));
    }

    @Test
    void elPacienteVeSusLaboratoriosConElProfesional() throws Exception {
        postJson(base() + "/laboratorios",
                "{'nombre':'Hemograma','resultados':[{'parametro':'Hb','valor':'13.5','unidad':'g/dL'}]}")
                .andExpect(status().isCreated());
        mvc.perform(get("/api/mi/laboratorios").cookie(sesionPaciente))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].resultados[0].parametro").value("Hb"))
                .andExpect(jsonPath("$[0].profesional").value("Laura Fernández"));
        mvc.perform(get(base() + "/laboratorios").cookie(sesionMedica)).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void elPacienteVeYDescargaSusImagenes() throws Exception {
        String id = subirImagen();
        mvc.perform(get("/api/mi/imagenes").cookie(sesionPaciente))
                .andExpect(jsonPath("$[0].descripcion").value("Radiografía"))
                .andExpect(jsonPath("$[0].profesional").value("Laura Fernández"));
        mvc.perform(get("/api/mi/imagenes/" + id + "/archivo").cookie(sesionPaciente))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(PNG));
        mvc.perform(get(base() + "/imagenes").cookie(sesionMedica)).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get(base() + "/imagenes/" + id + "/archivo").cookie(sesionMedica)).andExpect(status().isOk());
    }

    @Test
    void unPacienteNoPuedeVerLaImagenDeOtro() throws Exception {
        String id = subirImagen();
        pacientes.save(new Paciente("31222333", "Ana", "Gómez", encoder.encode(PASSWORD)));
        mvc.perform(get("/api/mi/imagenes/" + id + "/archivo").cookie(login("31222333", Rol.PACIENTE)))
                .andExpect(status().isNotFound());
    }

    @Test
    void unPacienteNoPuedeLeerLaHistoriaDeOtroPorId() throws Exception {
        Paciente otra = pacientes.save(new Paciente("31222333", "Ana", "Gómez", "x"));
        mvc.perform(get("/api/pacientes/" + otra.getId() + "/evoluciones").cookie(sesionPaciente))
                .andExpect(status().isForbidden());
    }

    @Test
    void rechazaUnArchivoQueNoEsImagen() throws Exception {
        mvc.perform(multipart(base() + "/imagenes")
                        .file(new MockMultipartFile("archivo", "x.png", "image/png", "<script>".getBytes()))
                        .param("descripcion", "trampa").cookie(sesionMedica))
                .andExpect(status().isBadRequest());
    }

    @Test
    void elProfesionalRegistraUnaRestriccion() throws Exception {
        postJson(base() + "/restricciones", "{'tipo':'ALERGIA','descripcion':'Penicilina'}")
                .andExpect(status().isCreated());
        mvc.perform(get(base()).cookie(sesionMedica))
                .andExpect(jsonPath("$.restricciones[0].descripcion").value("Penicilina"))
                .andExpect(jsonPath("$.restricciones[0].profesional").value("Laura Fernández"));
    }

    @Test
    void unPacienteNoPuedeRegistrarRestricciones() throws Exception {
        mvc.perform(post(base() + "/restricciones").cookie(sesionPaciente).contentType(MediaType.APPLICATION_JSON)
                .content(json("{'tipo':'ALERGIA','descripcion':'x'}"))).andExpect(status().isForbidden());
    }

    @Test
    void elProfesionalPrescribe() throws Exception {
        postJson(base() + "/prescripciones",
                "{'medicamento':'Ibuprofeno','dosis':400,'unidad':'mg','frecuencia':'cada 8 h','indicacion':'Dolor'}")
                .andExpect(status().isCreated());
        mvc.perform(get(base() + "/prescripciones").cookie(sesionMedica))
                .andExpect(jsonPath("$[0].medicamento").value("Ibuprofeno"))
                .andExpect(jsonPath("$[0].dosis").value(400.0));
    }

    @Test
    void rechazaPrescripcionIncompleta() throws Exception {
        for (String cuerpo : new String[]{
                "{'medicamento':'X','unidad':'mg','frecuencia':'8h','indicacion':'i'}",
                "{'medicamento':'X','dosis':1,'frecuencia':'8h','indicacion':'i'}",
                "{'medicamento':'X','dosis':1,'unidad':'mg','indicacion':'i'}",
                "{'medicamento':'X','dosis':1,'unidad':'mg','frecuencia':'8h'}"}) {
            postJson(base() + "/prescripciones", cuerpo).andExpect(status().isBadRequest());
        }
    }

    @Test
    void recursosInexistentesDan404() throws Exception {
        mvc.perform(get("/api/pacientes/no-existe").cookie(sesionMedica)).andExpect(status().isNotFound());
        profesionales.deleteAll();
        postJson(base() + "/evoluciones", "{'texto':'x','peso':70}").andExpect(status().isNotFound());
    }
}
