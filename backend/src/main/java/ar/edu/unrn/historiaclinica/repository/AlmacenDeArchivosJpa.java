package ar.edu.unrn.historiaclinica.repository;

import ar.edu.unrn.historiaclinica.model.NoEncontradoException;
import org.springframework.stereotype.Component;

@Component
public class AlmacenDeArchivosJpa implements AlmacenDeArchivos {
    private final ArchivoRepository archivos;

    public AlmacenDeArchivosJpa(ArchivoRepository archivos) {
        this.archivos = archivos;
    }

    @Override
    public String guardar(byte[] contenido) {
        return archivos.save(new Archivo(contenido)).getId();
    }

    @Override
    public byte[] leer(String id) {
        return archivos.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el archivo"))
                .getContenido();
    }
}
