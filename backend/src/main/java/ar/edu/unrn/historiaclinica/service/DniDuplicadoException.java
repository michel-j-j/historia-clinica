package ar.edu.unrn.historiaclinica.service;

public class DniDuplicadoException extends RuntimeException {
    public DniDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
