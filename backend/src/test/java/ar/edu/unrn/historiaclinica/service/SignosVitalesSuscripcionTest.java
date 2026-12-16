package ar.edu.unrn.historiaclinica.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SignosVitalesSuscripcionTest {
    private final SignosVitalesService servicio = new SignosVitalesService(null, null, null, null);
    private final SseEmitter emisor = mock(SseEmitter.class);

    @Test
    void seQuitaAlCompletarse() {
        servicio.suscribir(emisor);
        assertEquals(1, servicio.cantidadDeSuscriptores());
        ArgumentCaptor<Runnable> accion = ArgumentCaptor.forClass(Runnable.class);
        verify(emisor).onCompletion(accion.capture());
        accion.getValue().run();
        assertEquals(0, servicio.cantidadDeSuscriptores());
    }

    @Test
    void seQuitaPorTimeout() {
        servicio.suscribir(emisor);
        ArgumentCaptor<Runnable> accion = ArgumentCaptor.forClass(Runnable.class);
        verify(emisor).onTimeout(accion.capture());
        accion.getValue().run();
        assertEquals(0, servicio.cantidadDeSuscriptores());
    }

    @Test
    @SuppressWarnings("unchecked")
    void seQuitaAnteUnError() {
        servicio.suscribir(emisor);
        ArgumentCaptor<Consumer<Throwable>> accion = ArgumentCaptor.forClass(Consumer.class);
        verify(emisor).onError(accion.capture());
        accion.getValue().accept(new RuntimeException());
        assertEquals(0, servicio.cantidadDeSuscriptores());
    }

    @Test
    void seQuitaSiFallaElEnvio() throws IOException {
        doThrow(new IOException()).when(emisor).send(any(Object.class));
        servicio.suscribir(emisor);
        assertEquals(0, servicio.cantidadDeSuscriptores());
    }

    @Test
    void seQuitaSiYaEstabaCerrado() throws IOException {
        doThrow(new IllegalStateException()).when(emisor).send(any(Object.class));
        servicio.suscribir(emisor);
        assertEquals(0, servicio.cantidadDeSuscriptores());
    }
}
