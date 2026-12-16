package ar.edu.unrn.historiaclinica.web;

import ar.edu.unrn.historiaclinica.model.*;
import ar.edu.unrn.historiaclinica.service.DniDuplicadoException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ManejadorDeErrores {
    @ExceptionHandler(ReglaDeNegocioException.class)
    public ProblemDetail regla(ReglaDeNegocioException e) {
        return problema(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validacion(MethodArgumentNotValidException e) {
        return problema(HttpStatus.BAD_REQUEST, e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage()).sorted()
                .collect(Collectors.joining(". ")));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail credenciales(BadCredentialsException e) {
        return problema(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(OperacionProhibidaException.class)
    public ProblemDetail prohibido(OperacionProhibidaException e) {
        return problema(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(NoEncontradoException.class)
    public ProblemDetail noEncontrado(NoEncontradoException e) {
        return problema(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(DniDuplicadoException.class)
    public ProblemDetail duplicado(DniDuplicadoException e) {
        return problema(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail integridad(DataIntegrityViolationException e) {
        return problema(HttpStatus.CONFLICT, "El registro entra en conflicto con uno existente");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProblemDetail archivoGrande(MaxUploadSizeExceededException e) {
        return problema(HttpStatus.CONTENT_TOO_LARGE, "El archivo supera los 5 MB");
    }

    private ProblemDetail problema(HttpStatus estado, String detalle) {
        return ProblemDetail.forStatusAndDetail(estado, detalle);
    }
}
