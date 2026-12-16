package ar.edu.unrn.historiaclinica.repository;

/** Guarda el contenido binario de las imágenes. Cada rama tiene su implementación. */
public interface AlmacenDeArchivos {
    String guardar(byte[] contenido);

    byte[] leer(String id);
}
