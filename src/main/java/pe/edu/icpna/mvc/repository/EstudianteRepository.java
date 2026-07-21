package pe.edu.icpna.mvc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.icpna.mvc.model.Estudiante;

import java.util.Optional;
import java.util.List;

public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {
    List<Estudiante> findAllByOrderByApellidosAscNombresAsc();
    Optional<Estudiante> findByUsuarioUsernameIgnoreCase(String username);
    boolean existsByCodigoAlumnoIgnoreCase(String codigoAlumno);
    boolean existsByCorreoIgnoreCase(String correo);
    boolean existsByUsuarioIdUsuario(Long usuarioId);
}
