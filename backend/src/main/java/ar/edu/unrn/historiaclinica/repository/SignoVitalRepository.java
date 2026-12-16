package ar.edu.unrn.historiaclinica.repository;

import ar.edu.unrn.historiaclinica.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SignoVitalRepository extends JpaRepository<SignoVital, String> {
    Optional<SignoVital> findFirstByPacienteIdOrderByFechaDesc(String pacienteId);
}
