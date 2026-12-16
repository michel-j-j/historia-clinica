package ar.edu.unrn.historiaclinica.config;

import ar.edu.unrn.historiaclinica.TestBase;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import static org.junit.jupiter.api.Assertions.*;

class DatosDemoTest extends TestBase {
    @Test
    void cargaLosUsuariosDeEjemploUnaSolaVez() {
        DatosDemo demo = new DatosDemo(profesionales, pacientes, evoluciones, encoder, reloj);
        demo.run(new DefaultApplicationArguments());
        demo.run(new DefaultApplicationArguments());
        assertTrue(profesionales.findByDni("20000000").isPresent());
        assertTrue(pacientes.findByDni("30000000").orElseThrow().isInternado());
        assertEquals(1, evoluciones.count());
    }
}
