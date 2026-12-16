package ar.edu.unrn.historiaclinica.config;

import ar.edu.unrn.historiaclinica.TestBase;
import ar.edu.unrn.historiaclinica.model.Evolucion;
import ar.edu.unrn.historiaclinica.model.NoEncontradoException;
import ar.edu.unrn.historiaclinica.model.SignoVital;
import ar.edu.unrn.historiaclinica.repository.AlmacenDeArchivos;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import static org.junit.jupiter.api.Assertions.*;

/** Tests propios de esta rama: lo que en SQL venía dado y en MongoDB hay que garantizar. */
class MongoConfigTest extends TestBase {
    @Autowired private MongoTemplate mongo;
    @Autowired private PlatformTransactionManager transacciones;
    @Autowired private AlmacenDeArchivos almacen;

    @Test
    void elIndiceUnicoDeDniExisteDeVerdad() {
        mongo.insert(new Document("_id", "a").append("dni", "99999999"), "pacientes");
        assertThrows(DuplicateKeyException.class,
                () -> mongo.insert(new Document("_id", "b").append("dni", "99999999"), "pacientes"));
    }

    @Test
    void siLaTransaccionFallaNoQuedaLaEvolucion() {
        TransactionTemplate tx = new TransactionTemplate(transacciones);
        assertThrows(IllegalStateException.class, () -> tx.executeWithoutResult(estado -> {
            evoluciones.save(new Evolucion(paciente, medica, "se revierte", 70, reloj.instant()));
            throw new IllegalStateException("falla a mitad de camino");
        }));
        assertEquals(0, evoluciones.count());
    }

    @Test
    void creaLaTimeSeriesCollectionUnaSolaVez() throws Exception {
        mongo.dropCollection(SignoVital.class);
        new MongoConfig().coleccionDeSignosVitales(mongo).run(new DefaultApplicationArguments());
        new MongoConfig().coleccionDeSignosVitales(mongo).run(new DefaultApplicationArguments());
        Document info = mongo.getDb().listCollections()
                .filter(new Document("name", "signosVitales")).first();
        assertEquals("timeseries", info.getString("type"));
    }

    @Test
    void leerUnArchivoInexistenteFalla() {
        assertThrows(NoEncontradoException.class, () -> almacen.leer("no-existe"));
    }

    @Test
    void unErrorDeLecturaDeGridFsSePropaga() throws IOException {
        GridFsTemplate roto = org.mockito.Mockito.mock(GridFsTemplate.class, org.mockito.Mockito.RETURNS_DEEP_STUBS);
        InputStream in = org.mockito.Mockito.mock(InputStream.class);
        org.mockito.Mockito.when(in.readAllBytes()).thenThrow(new IOException());
        org.mockito.Mockito.when(roto.getResource(org.mockito.ArgumentMatchers.any(com.mongodb.client.gridfs.model.GridFSFile.class))
                .getInputStream()).thenReturn(in);
        assertThrows(UncheckedIOException.class,
                () -> new ar.edu.unrn.historiaclinica.repository.AlmacenDeArchivosGridFs(roto).leer("x"));
    }
}
