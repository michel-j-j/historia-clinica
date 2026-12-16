package ar.edu.unrn.historiaclinica.config;

import ar.edu.unrn.historiaclinica.model.SignoVital;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.data.mongodb.core.MongoTemplate;

@Configuration
public class MongoConfig {
    /** MongoDB no activa transacciones por defecto: sin este bean, @Transactional no hace nada. */
    @Bean
    public MongoTransactionManager transactionManager(MongoDatabaseFactory factory) {
        return new MongoTransactionManager(factory);
    }

    /** Una time series collection hay que crearla explícitamente antes del primer insert. */
    @Bean
    public ApplicationRunner coleccionDeSignosVitales(MongoTemplate mongo) {
        return args -> {
            if (!mongo.collectionExists(SignoVital.class)) {
                mongo.createCollection(SignoVital.class);
            }
        };
    }
}
