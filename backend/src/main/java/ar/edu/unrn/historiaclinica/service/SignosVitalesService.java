package ar.edu.unrn.historiaclinica.service;

import ar.edu.unrn.historiaclinica.model.*;
import ar.edu.unrn.historiaclinica.repository.*;
import ar.edu.unrn.historiaclinica.web.Dtos.*;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.time.Clock;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SignosVitalesService {
    private final SignoVitalRepository signos;
    private final PacienteRepository pacientes;
    private final PacienteService pacienteService;
    private final Clock clock;
    private final Set<SseEmitter> suscriptores = ConcurrentHashMap.newKeySet();

    public SignosVitalesService(SignoVitalRepository signos, PacienteRepository pacientes,
                                PacienteService pacienteService, Clock clock) {
        this.signos = signos;
        this.pacientes = pacientes;
        this.pacienteService = pacienteService;
        this.clock = clock;
    }

    public SignoVitalResponse registrar(String pacienteId, SignoVitalRequest d) {
        if (!pacienteService.obtener(pacienteId).isInternado()) {
            throw new ReglaDeNegocioException("El paciente no está internado");
        }
        SignoVitalResponse medicion = SignoVitalResponse.de(signos.save(new SignoVital(pacienteId, clock.instant(),
                d.frecuenciaCardiaca(), d.presionSistolica(), d.presionDiastolica(), d.saturacion(), d.temperatura())));
        suscriptores.forEach(emisor -> enviar(emisor, medicion));
        return medicion;
    }

    public List<InternadoResponse> internados() {
        return pacientes.findByInternadoTrueOrderByApellidoAsc().stream()
                .map(p -> new InternadoResponse(p.getId(), p.getNombre() + " " + p.getApellido(), p.getDni(),
                        signos.findFirstByPacienteIdOrderByFechaDesc(p.getId())
                                .map(SignoVitalResponse::de).orElse(null)))
                .toList();
    }

    public SseEmitter suscribir(SseEmitter emisor) {
        suscriptores.add(emisor);
        Runnable quitar = () -> suscriptores.remove(emisor);
        emisor.onCompletion(quitar);
        emisor.onTimeout(quitar);
        emisor.onError(e -> quitar.run());
        enviar(emisor, "conectado");
        return emisor;
    }

    int cantidadDeSuscriptores() {
        return suscriptores.size();
    }

    private void enviar(SseEmitter emisor, Object dato) {
        try {
            emisor.send(dato);
        } catch (IOException | IllegalStateException e) {
            suscriptores.remove(emisor);
        }
    }
}
