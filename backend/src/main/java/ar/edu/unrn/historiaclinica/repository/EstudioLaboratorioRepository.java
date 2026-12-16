package ar.edu.unrn.historiaclinica.repository;

import ar.edu.unrn.historiaclinica.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface EstudioLaboratorioRepository extends MongoRepository<EstudioLaboratorio, String> {
    List<EstudioLaboratorio> findByPacienteOrderByFechaDesc(Paciente paciente);
}
