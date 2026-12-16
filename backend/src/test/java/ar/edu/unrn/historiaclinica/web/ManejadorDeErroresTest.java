package ar.edu.unrn.historiaclinica.web;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ManejadorDeErroresTest {
    private final ManejadorDeErrores manejador = new ManejadorDeErrores();

    @Test
    void violacionDeUnicidadEsConflicto() {
        assertEquals(409, manejador.integridad(new DataIntegrityViolationException("dni")).getStatus());
    }

    @Test
    void archivoDemasiadoGrandeEs413() {
        assertEquals(413, manejador.archivoGrande(new MaxUploadSizeExceededException(1)).getStatus());
    }
}
