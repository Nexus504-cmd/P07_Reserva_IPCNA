package pe.edu.icpna.mvc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.icpna.mvc.model.Usuario;

import java.util.Optional;
import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    List<Usuario> findAllByOrderByUsernameAsc();
    Optional<Usuario> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCase(String username);
}
