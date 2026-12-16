package ar.edu.unrn.historiaclinica.web;

import ar.edu.unrn.historiaclinica.service.*;
import ar.edu.unrn.historiaclinica.service.ExportacionService.Formato;
import ar.edu.unrn.historiaclinica.web.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.List;

/** Endpoints del rol PROFESIONAL (ver SecurityConfig). */
@RestController
@RequestMapping("/api")
public class ProfesionalController {
    private final PacienteService pacientes;
    private final ProfesionalService profesionales;
    private final EvolucionService evoluciones;
    private final EstudiosService estudios;
    private final PrescripcionService prescripciones;
    private final SignosVitalesService signos;
    private final ExportacionService exportacion;

    public ProfesionalController(PacienteService pacientes, ProfesionalService profesionales,
                                 EvolucionService evoluciones, EstudiosService estudios,
                                 PrescripcionService prescripciones, SignosVitalesService signos,
                                 ExportacionService exportacion) {
        this.pacientes = pacientes;
        this.profesionales = profesionales;
        this.evoluciones = evoluciones;
        this.estudios = estudios;
        this.prescripciones = prescripciones;
        this.signos = signos;
        this.exportacion = exportacion;
    }

    @PostMapping("/profesionales")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfesionalResponse altaProfesional(@Valid @RequestBody AltaProfesionalRequest datos) {
        return profesionales.alta(datos);
    }

    @PostMapping("/pacientes")
    @ResponseStatus(HttpStatus.CREATED)
    public PacienteResponse altaPaciente(@Valid @RequestBody AltaPacienteRequest datos) {
        return pacientes.alta(datos);
    }

    @GetMapping("/pacientes")
    public PaginaResponse<PacienteResponse> buscar(@RequestParam(defaultValue = "") String q,
                                                   @RequestParam(defaultValue = "0") int pagina) {
        return pacientes.buscar(q, pagina);
    }

    @GetMapping("/pacientes/{id}")
    public PacienteResponse ver(@PathVariable String id) {
        return PacienteResponse.de(pacientes.obtener(id));
    }

    @PutMapping("/pacientes/{id}/internacion")
    public PacienteResponse internacion(@PathVariable String id, @Valid @RequestBody InternacionRequest datos) {
        return pacientes.cambiarInternacion(id, datos.internado());
    }

    @PostMapping("/pacientes/{id}/restricciones")
    @ResponseStatus(HttpStatus.CREATED)
    public PacienteResponse restriccion(@PathVariable String id, @AuthenticationPrincipal SesionResponse sesion,
                                        @Valid @RequestBody RestriccionRequest datos) {
        return pacientes.agregarRestriccion(id, sesion.id(), datos);
    }

    @GetMapping("/pacientes/{id}/evoluciones")
    public PaginaResponse<EvolucionResponse> evoluciones(@PathVariable String id,
                                                         @RequestParam(defaultValue = "0") int pagina) {
        return evoluciones.listar(id, pagina);
    }

    @PostMapping("/pacientes/{id}/evoluciones")
    @ResponseStatus(HttpStatus.CREATED)
    public EvolucionResponse crearEvolucion(@PathVariable String id, @AuthenticationPrincipal SesionResponse sesion,
                                            @Valid @RequestBody EvolucionRequest datos) {
        return evoluciones.crear(id, sesion.id(), datos);
    }

    @PutMapping("/evoluciones/{id}")
    public EvolucionResponse editarEvolucion(@PathVariable String id, @AuthenticationPrincipal SesionResponse sesion,
                                             @Valid @RequestBody EvolucionRequest datos) {
        return evoluciones.editar(id, sesion.id(), datos);
    }

    @GetMapping("/pacientes/{id}/laboratorios")
    public List<LaboratorioResponse> laboratorios(@PathVariable String id) {
        return estudios.laboratorios(id);
    }

    @PostMapping("/pacientes/{id}/laboratorios")
    @ResponseStatus(HttpStatus.CREATED)
    public LaboratorioResponse cargarLaboratorio(@PathVariable String id, @AuthenticationPrincipal SesionResponse sesion,
                                                 @Valid @RequestBody LaboratorioRequest datos) {
        return estudios.cargarLaboratorio(id, sesion.id(), datos);
    }

    @GetMapping("/pacientes/{id}/imagenes")
    public List<ImagenResponse> imagenes(@PathVariable String id) {
        return estudios.imagenes(id);
    }

    @PostMapping(value = "/pacientes/{id}/imagenes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ImagenResponse cargarImagen(@PathVariable String id, @AuthenticationPrincipal SesionResponse sesion,
                                       @RequestParam String descripcion, @RequestParam MultipartFile archivo)
            throws IOException {
        return estudios.cargarImagen(id, sesion.id(), descripcion, archivo.getBytes());
    }

    @GetMapping("/pacientes/{id}/imagenes/{imagenId}/archivo")
    public ResponseEntity<byte[]> archivo(@PathVariable String id, @PathVariable String imagenId) {
        EstudiosService.ArchivoDeImagen archivo = estudios.archivo(id, imagenId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(archivo.contentType()))
                .body(archivo.contenido());
    }

    @GetMapping("/pacientes/{id}/prescripciones")
    public List<PrescripcionResponse> prescripciones(@PathVariable String id) {
        return prescripciones.listar(id);
    }

    @PostMapping("/pacientes/{id}/prescripciones")
    @ResponseStatus(HttpStatus.CREATED)
    public PrescripcionResponse prescribir(@PathVariable String id, @AuthenticationPrincipal SesionResponse sesion,
                                           @Valid @RequestBody PrescripcionRequest datos) {
        return prescripciones.prescribir(id, sesion.id(), datos);
    }

    @GetMapping("/pacientes/{id}/exportacion")
    public ResponseEntity<byte[]> exportar(@PathVariable String id, @RequestParam Formato formato)
            throws IOException {
        String nombre = "historia-clinica." + formato.name().toLowerCase();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, formato.contentType())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(nombre).build().toString())
                .body(exportacion.exportar(id, formato));
    }

    @GetMapping("/internados")
    public List<InternadoResponse> internados() {
        return signos.internados();
    }

    @GetMapping(value = "/internados/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return signos.suscribir(new SseEmitter(0L));
    }

    @PostMapping("/pacientes/{id}/signos")
    @ResponseStatus(HttpStatus.CREATED)
    public SignoVitalResponse registrarSignos(@PathVariable String id, @Valid @RequestBody SignoVitalRequest datos) {
        return signos.registrar(id, datos);
    }
}
