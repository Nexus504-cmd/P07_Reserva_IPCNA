package pe.edu.icpna.mvc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.icpna.mvc.model.AsesorAcademico;

import java.util.List;

public interface AsesorAcademicoRepository extends JpaRepository<AsesorAcademico, Long> {
    List<AsesorAcademico> findAllByOrderByApellidosAscNombresAsc();
    boolean existsByCorreoIgnoreCase(String correo);
    boolean existsByCorreoIgnoreCaseAndIdAsesorNot(String correo, Long idAsesor);
}
