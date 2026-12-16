package ar.edu.unrn.historiaclinica.model;

public class OperacionProhibidaException extends RuntimeException {
    public OperacionProhibidaException(String mensaje) {
        super(mensaje);
    }
}
