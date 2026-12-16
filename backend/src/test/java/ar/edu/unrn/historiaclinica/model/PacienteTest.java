package ar.edu.unrn.historiaclinica.model;

import org.junit.jupiter.api.Test;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PacienteTest {
    private final Paciente paciente = new Paciente("30111222", "Juan", "Pérez", "hash");

    @Test
    void arrancaSinRestriccionesNiInternacion() {
        assertTrue(paciente.getRestricciones().isEmpty());
        assertFalse(paciente.isInternado());
        assertNull(paciente.getPeso());
    }

    @Test
    void lasRestriccionesSoloSeAgreganPorElMetodoDelModelo() {
        RestriccionMedica r = new RestriccionMedica("ALERGIA", "Penicilina", Instant.now(), null);
        paciente.agregarRestriccion(r);
        assertEquals(1, paciente.getRestricciones().size());
        assertThrows(UnsupportedOperationException.class, () -> paciente.getRestricciones().clear());
    }

    @Test
    void actualizaPesoEInternacion() {
        paciente.actualizarPeso(80);
        paciente.cambiarInternacion(true);
        assertEquals(80, paciente.getPeso());
        assertTrue(paciente.isInternado());
    }
}
