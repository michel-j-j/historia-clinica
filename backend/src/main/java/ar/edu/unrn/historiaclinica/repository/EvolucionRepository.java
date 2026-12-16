package ar.edu.unrn.historiaclinica.repository;

import ar.edu.unrn.historiaclinica.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EvolucionRepository extends JpaRepository<Evolucion, String> {
    Page<Evolucion> findByPaciente(Paciente paciente, Pageable pageable);

    List<Evolucion> findByPacienteOrderByCreadaEnDesc(Paciente paciente);

    Optional<Evolucion> findFirstByPacienteOrderByCreadaEnDesc(Paciente paciente);
}
