package ar.edu.unrn.historiaclinica.web;

import ar.edu.unrn.historiaclinica.TestBase;
import ar.edu.unrn.historiaclinica.model.*;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Requerimiento 9. */
class ExportacionTest extends TestBase {
    @BeforeEach
    void historiaCompleta() {
        Instant t = reloj.instant();
        paciente.agregarRestriccion(new RestriccionMedica("ALERGIA", "Penicilina", t, medica));
        paciente = pacientes.save(paciente);
        evoluciones.save(new Evolucion(paciente, medica, "Control anual", 70, t));
        laboratorios.save(new EstudioLaboratorio(paciente, medica, "Hemograma",
                List.of(new ResultadoLaboratorio("Hb", "13.5", "g/dL")), t));
        imagenes.save(new Imagen(paciente, medica, "Radiografía", "image/png", "archivo", t));
        prescripciones.save(new Prescripcion(paciente, medica, "Ibuprofeno", 400, "mg", "cada 8 h", "Dolor", t));
    }

    private byte[] exportar(String formato) throws Exception {
        return mvc.perform(get("/api/pacientes/" + paciente.getId() + "/exportacion?formato=" + formato)
                        .cookie(sesionMedica))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
    }

    @Test
    void csvContieneTodosLosTiposDeRegistro() throws Exception {
        String csv = new String(exportar("CSV"), StandardCharsets.UTF_8);
        for (String esperado : List.of("Penicilina", "Control anual", "Hb = 13.5", "Radiografía", "Ibuprofeno")) {
            assertTrue(csv.contains(esperado), esperado);
        }
    }

    @Test
    void xlsSePuedeAbrir() throws Exception {
        try (HSSFWorkbook libro = new HSSFWorkbook(new ByteArrayInputStream(exportar("XLS")))) {
            assertEquals(5, libro.getSheetAt(0).getLastRowNum());
        }
    }

    @Test
    void pdfSePuedeAbrir() throws Exception {
        PdfReader lector = new PdfReader(exportar("PDF"));
        assertTrue(new PdfTextExtractor(lector).getTextFromPage(1).contains("Ibuprofeno"));
        lector.close();
    }

    @Test
    void unPacienteNoPuedeExportar() throws Exception {
        mvc.perform(get("/api/pacientes/" + paciente.getId() + "/exportacion?formato=CSV").cookie(sesionPaciente))
                .andExpect(status().isForbidden());
    }
}
