package pe.edu.icpna.mvc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.icpna.mvc.model.Reporte;

import java.util.List;

public interface ReporteRepository extends JpaRepository<Reporte, Long> {
    List<Reporte> findTop5ByOrderByFechaGeneracionDesc();
    boolean existsByGeneradoPorIdUsuario(Long usuarioId);
}
