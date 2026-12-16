package ar.edu.unrn.historiaclinica.service;

import ar.edu.unrn.historiaclinica.model.ReglaDeNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class ValidacionesTest {
    @Test
    void reconocePngYJpeg() {
        assertEquals("image/png", EstudiosService.detectarTipo(new byte[]{(byte) 0x89, 'P', 'N', 'G', 1}));
        assertEquals("image/jpeg", EstudiosService.detectarTipo(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF}));
    }

    @Test
    void rechazaOtrosContenidos() {
        assertThrows(ReglaDeNegocioException.class, () -> EstudiosService.detectarTipo("<html>".getBytes()));
        assertThrows(ReglaDeNegocioException.class, () -> EstudiosService.detectarTipo(new byte[0]));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "hola|\"hola\"",
            "=1+1|\"'=1+1\"",
            "+54|\"'+54\"",
            "-3|\"'-3\"",
            "@cmd|\"'@cmd\""})
    void escapaCeldasCsv(String entrada, String esperado) {
        assertEquals(esperado, ExportacionService.celdaCsv(entrada));
    }

    @Test
    void duplicaLasComillas() {
        assertEquals("\"dice \"\"hola\"\"\"", ExportacionService.celdaCsv("dice \"hola\""));
    }
}
