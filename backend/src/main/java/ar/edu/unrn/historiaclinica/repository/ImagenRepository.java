package ar.edu.unrn.historiaclinica.repository;

import ar.edu.unrn.historiaclinica.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface ImagenRepository extends MongoRepository<Imagen, String> {
    List<Imagen> findByPacienteOrderByFechaDesc(Paciente paciente);
}
