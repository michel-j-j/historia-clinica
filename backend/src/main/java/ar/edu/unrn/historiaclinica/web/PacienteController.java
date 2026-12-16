package ar.edu.unrn.historiaclinica.web;

import ar.edu.unrn.historiaclinica.service.*;
import ar.edu.unrn.historiaclinica.web.Dtos.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/** Endpoints del rol PACIENTE: solo lectura y siempre sobre el paciente autenticado. */
@RestController
@RequestMapping("/api/mi")
public class PacienteController {
    private final EvolucionService evoluciones;
    private final EstudiosService estudios;

    public PacienteController(EvolucionService evoluciones, EstudiosService estudios) {
        this.evoluciones = evoluciones;
        this.estudios = estudios;
    }

    @GetMapping("/evoluciones")
    public PaginaResponse<EvolucionResponse> evoluciones(@AuthenticationPrincipal SesionResponse sesion,
                                                         @RequestParam(defaultValue = "0") int pagina) {
        return evoluciones.listar(sesion.id(), pagina);
    }

    @GetMapping("/laboratorios")
    public List<LaboratorioResponse> laboratorios(@AuthenticationPrincipal SesionResponse sesion) {
        return estudios.laboratorios(sesion.id());
    }

    @GetMapping("/imagenes")
    public List<ImagenResponse> imagenes(@AuthenticationPrincipal SesionResponse sesion) {
        return estudios.imagenes(sesion.id());
    }

    @GetMapping("/imagenes/{imagenId}/archivo")
    public ResponseEntity<byte[]> archivo(@AuthenticationPrincipal SesionResponse sesion,
                                          @PathVariable String imagenId) {
        EstudiosService.ArchivoDeImagen archivo = estudios.archivo(sesion.id(), imagenId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(archivo.contentType()))
                .body(archivo.contenido());
    }
}
