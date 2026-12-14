package cl.duoc.zaror.finanzas.repository;

import cl.duoc.zaror.finanzas.model.Rol;
import cl.duoc.zaror.finanzas.model.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    long countByRol(Rol rol);
}
