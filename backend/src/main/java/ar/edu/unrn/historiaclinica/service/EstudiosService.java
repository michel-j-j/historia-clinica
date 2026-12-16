package ar.edu.unrn.historiaclinica.service;

import ar.edu.unrn.historiaclinica.model.*;
import ar.edu.unrn.historiaclinica.repository.*;
import ar.edu.unrn.historiaclinica.web.Dtos.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.util.List;

/** Análisis de laboratorio e imágenes. */
@Service
public class EstudiosService {
    public record ArchivoDeImagen(String contentType, byte[] contenido) {}

    private final EstudioLaboratorioRepository laboratorios;
    private final ImagenRepository imagenes;
    private final AlmacenDeArchivos almacen;
    private final PacienteService pacientes;
    private final ProfesionalService profesionales;
    private final Clock clock;

    public EstudiosService(EstudioLaboratorioRepository laboratorios, ImagenRepository imagenes,
                           AlmacenDeArchivos almacen, PacienteService pacientes,
                           ProfesionalService profesionales, Clock clock) {
        this.laboratorios = laboratorios;
        this.imagenes = imagenes;
        this.almacen = almacen;
        this.pacientes = pacientes;
        this.profesionales = profesionales;
        this.clock = clock;
    }

    @Transactional
    public LaboratorioResponse cargarLaboratorio(String pacienteId, String profesionalId, LaboratorioRequest datos) {
        List<ResultadoLaboratorio> resultados = datos.resultados().stream()
                .map(r -> new ResultadoLaboratorio(r.parametro(), r.valor(), r.unidad())).toList();
        return LaboratorioResponse.de(laboratorios.save(new EstudioLaboratorio(pacientes.obtener(pacienteId),
                profesionales.obtener(profesionalId), datos.nombre(), resultados, clock.instant())));
    }

    @Transactional(readOnly = true)
    public List<LaboratorioResponse> laboratorios(String pacienteId) {
        return laboratorios.findByPacienteOrderByFechaDesc(pacientes.obtener(pacienteId)).stream()
                .map(LaboratorioResponse::de).toList();
    }

    @Transactional
    public ImagenResponse cargarImagen(String pacienteId, String profesionalId, String descripcion, byte[] contenido) {
        String contentType = detectarTipo(contenido);
        Paciente paciente = pacientes.obtener(pacienteId);
        Profesional profesional = profesionales.obtener(profesionalId);
        return ImagenResponse.de(imagenes.save(new Imagen(paciente, profesional, descripcion, contentType,
                almacen.guardar(contenido), clock.instant())));
    }

    @Transactional(readOnly = true)
    public List<ImagenResponse> imagenes(String pacienteId) {
        return imagenes.findByPacienteOrderByFechaDesc(pacientes.obtener(pacienteId)).stream()
                .map(ImagenResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ArchivoDeImagen archivo(String pacienteId, String imagenId) {
        Imagen imagen = imagenes.findById(imagenId)
                .filter(i -> i.getPaciente().getId().equals(pacienteId))
                .orElseThrow(() -> new NoEncontradoException("No existe la imagen"));
        return new ArchivoDeImagen(imagen.getContentType(), almacen.leer(imagen.getArchivoId()));
    }

    /** El tipo se decide por los primeros bytes del archivo y no por lo que declara el cliente. */
    static String detectarTipo(byte[] b) {
        if (empiezaCon(b, 0x89, 'P', 'N', 'G')) {
            return "image/png";
        }
        if (empiezaCon(b, 0xFF, 0xD8, 0xFF)) {
            return "image/jpeg";
        }
        throw new ReglaDeNegocioException("Solo se aceptan imágenes PNG o JPEG");
    }

    private static boolean empiezaCon(byte[] b, int... firma) {
        if (b.length < firma.length) {
            return false;
        }
        for (int i = 0; i < firma.length; i++) {
            if ((b[i] & 0xFF) != firma[i]) {
                return false;
            }
        }
        return true;
    }
}
