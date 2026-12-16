package ar.edu.unrn.historiaclinica.repository;

import ar.edu.unrn.historiaclinica.model.NoEncontradoException;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Component;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Optional;
import java.util.UUID;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

/** Los archivos se guardan en GridFS. El id público es el filename (un UUID). */
@Component
public class AlmacenDeArchivosGridFs implements AlmacenDeArchivos {
    private final GridFsTemplate gridFs;

    public AlmacenDeArchivosGridFs(GridFsTemplate gridFs) {
        this.gridFs = gridFs;
    }

    @Override
    public String guardar(byte[] contenido) {
        String id = UUID.randomUUID().toString();
        gridFs.store(new ByteArrayInputStream(contenido), id);
        return id;
    }

    @Override
    public byte[] leer(String id) {
        return Optional.ofNullable(gridFs.findOne(query(where("filename").is(id))))
                .map(gridFs::getResource)
                .map(recurso -> {
                    try (InputStream in = recurso.getInputStream()) {
                        return in.readAllBytes();
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                })
                .orElseThrow(() -> new NoEncontradoException("No existe el archivo"));
    }
}
