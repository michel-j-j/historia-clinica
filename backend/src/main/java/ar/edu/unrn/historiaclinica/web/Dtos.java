package ar.edu.unrn.historiaclinica.web;

import ar.edu.unrn.historiaclinica.model.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.List;

public final class Dtos {
    private Dtos() {
    }

    public record LoginRequest(@NotBlank String dni, @NotBlank String password, @NotNull Rol rol) {}

    public record SesionResponse(String id, String nombre, Rol rol) {}

    public record AltaPacienteRequest(
            @NotNull @Pattern(regexp = "\\d{7,8}", message = "El DNI debe tener 7 u 8 dígitos") String dni,
            @NotBlank String nombre, @NotBlank String apellido,
            @NotNull @Size(min = 8, max = 72) String password) {}

    public record AltaProfesionalRequest(
            @NotNull @Pattern(regexp = "\\d{7,8}", message = "El DNI debe tener 7 u 8 dígitos") String dni,
            @NotBlank String nombre, @NotBlank String apellido, @NotBlank String matricula,
            @NotNull @Size(min = 8, max = 72) String password) {}

    public record ProfesionalResponse(String id, String dni, String nombre, String matricula) {
        public static ProfesionalResponse de(Profesional p) {
            return new ProfesionalResponse(p.getId(), p.getDni(), p.getNombreCompleto(), p.getMatricula());
        }
    }

    public record RestriccionRequest(@NotBlank String tipo, @NotBlank @Size(max = 1000) String descripcion) {}

    public record RestriccionResponse(String tipo, String descripcion, Instant fecha, String profesional) {
        public static RestriccionResponse de(RestriccionMedica r) {
            return new RestriccionResponse(r.getTipo(), r.getDescripcion(), r.getFecha(),
                    r.getProfesional().getNombreCompleto());
        }
    }

    public record PacienteResponse(String id, String dni, String nombre, String apellido, Double peso,
                                   boolean internado, List<RestriccionResponse> restricciones) {
        public static PacienteResponse de(Paciente p) {
            return new PacienteResponse(p.getId(), p.getDni(), p.getNombre(), p.getApellido(), p.getPeso(),
                    p.isInternado(), p.getRestricciones().stream().map(RestriccionResponse::de).toList());
        }
    }

    public record InternacionRequest(@NotNull Boolean internado) {}

    public record EvolucionRequest(
            @NotBlank @Size(max = 5000) String texto,
            @NotNull(message = "El peso es obligatorio") Double peso) {}

    public record EvolucionResponse(String id, String texto, double peso, Instant creadaEn, Instant editableHasta,
                                    String profesionalId, String profesional) {
        public static EvolucionResponse de(Evolucion e) {
            return new EvolucionResponse(e.getId(), e.getTexto(), e.getPeso(), e.getCreadaEn(), e.getEditableHasta(),
                    e.getProfesional().getId(), e.getProfesional().getNombreCompleto());
        }
    }

    public record PaginaResponse<T>(List<T> contenido, int pagina, int totalPaginas, long total) {}

    public record ResultadoDto(@NotBlank String parametro, @NotBlank String valor, String unidad) {}

    public record LaboratorioRequest(@NotBlank String nombre, @NotEmpty @Valid List<ResultadoDto> resultados) {}

    public record LaboratorioResponse(String id, String nombre, Instant fecha, List<ResultadoDto> resultados,
                                      String profesional) {
        public static LaboratorioResponse de(EstudioLaboratorio e) {
            return new LaboratorioResponse(e.getId(), e.getNombre(), e.getFecha(),
                    e.getResultados().stream()
                            .map(r -> new ResultadoDto(r.getParametro(), r.getValor(), r.getUnidad())).toList(),
                    e.getProfesional().getNombreCompleto());
        }
    }

    public record ImagenResponse(String id, String descripcion, String contentType, Instant fecha, String profesional) {
        public static ImagenResponse de(Imagen i) {
            return new ImagenResponse(i.getId(), i.getDescripcion(), i.getContentType(), i.getFecha(),
                    i.getProfesional().getNombreCompleto());
        }
    }

    public record PrescripcionRequest(
            @NotBlank String medicamento, @NotNull @Positive Double dosis, @NotBlank String unidad,
            @NotBlank String frecuencia, @NotBlank @Size(max = 1000) String indicacion) {}

    public record PrescripcionResponse(String id, String medicamento, double dosis, String unidad, String frecuencia,
                                       String indicacion, Instant fecha, String profesional) {
        public static PrescripcionResponse de(Prescripcion p) {
            return new PrescripcionResponse(p.getId(), p.getMedicamento(), p.getDosis(), p.getUnidad(),
                    p.getFrecuencia(), p.getIndicacion(), p.getFecha(), p.getProfesional().getNombreCompleto());
        }
    }

    public record SignoVitalRequest(
            @NotNull @Min(0) @Max(350) Integer frecuenciaCardiaca,
            @NotNull @Min(0) @Max(350) Integer presionSistolica,
            @NotNull @Min(0) @Max(300) Integer presionDiastolica,
            @NotNull @Min(0) @Max(100) Integer saturacion,
            @NotNull @DecimalMin("20") @DecimalMax("47") Double temperatura) {}

    public record SignoVitalResponse(String pacienteId, Instant fecha, int frecuenciaCardiaca, int presionSistolica,
                                     int presionDiastolica, int saturacion, double temperatura) {
        public static SignoVitalResponse de(SignoVital s) {
            return new SignoVitalResponse(s.getPacienteId(), s.getFecha(), s.getFrecuenciaCardiaca(),
                    s.getPresionSistolica(), s.getPresionDiastolica(), s.getSaturacion(), s.getTemperatura());
        }
    }

    public record InternadoResponse(String id, String nombre, String dni, SignoVitalResponse ultimo) {}
}
