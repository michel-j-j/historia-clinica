package ar.edu.unrn.historiaclinica.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

/** Tests unitarios del modelo de objetos: sin Spring y sin base de datos. */
class EvolucionTest {
    private final Instant inicio = Instant.parse("2026-12-15T10:00:00Z");
    private final Profesional autora = new Profesional("20111222", "Laura", "Fernández", "MP 1", "hash");
    private final Paciente paciente = new Paciente("30111222", "Juan", "Pérez", "hash");
    private final Evolucion evolucion = new Evolucion(paciente, autora, "Ingreso", 70, inicio);

    @Test
    void sePuedeEditarALos29Minutos() {
        evolucion.editar(autora.getId(), "Corregida", 71, inicio.plus(Duration.ofMinutes(29)));
        assertEquals("Corregida", evolucion.getTexto());
        assertEquals(71, evolucion.getPeso());
    }

    @Test
    void sePuedeEditarEnElLimiteExacto() {
        evolucion.editar(autora.getId(), "Límite", 70, inicio.plus(Duration.ofMinutes(30)));
        assertEquals("Límite", evolucion.getTexto());
    }

    @Test
    void esInmutableUnSegundoDespuesDelLimite() {
        Instant tarde = inicio.plus(Duration.ofMinutes(30)).plusSeconds(1);
        assertThrows(ReglaDeNegocioException.class, () -> evolucion.editar(autora.getId(), "Tarde", 70, tarde));
        assertEquals("Ingreso", evolucion.getTexto());
    }

    @Test
    void soloLaEditaQuienLaCargo() {
        assertThrows(OperacionProhibidaException.class, () -> evolucion.editar("otro", "x", 70, inicio));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1, 701, Double.NaN})
    void rechazaPesosInvalidosAlCrear(double peso) {
        assertThrows(ReglaDeNegocioException.class, () -> new Evolucion(paciente, autora, "x", peso, inicio));
    }

    @Test
    void rechazaPesoInvalidoAlEditar() {
        assertThrows(ReglaDeNegocioException.class, () -> evolucion.editar(autora.getId(), "x", 0, inicio));
    }
}
