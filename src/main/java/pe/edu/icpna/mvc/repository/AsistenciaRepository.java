package pe.edu.icpna.mvc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.icpna.mvc.model.Asistencia;
import pe.edu.icpna.mvc.model.EstadoAsistencia;

import java.util.Optional;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {
    Optional<Asistencia> findByReservaIdReserva(Long reservaId);
    long countByEstadoAsistencia(EstadoAsistencia estado);
    boolean existsByRegistradoPorIdUsuario(Long usuarioId);
}
