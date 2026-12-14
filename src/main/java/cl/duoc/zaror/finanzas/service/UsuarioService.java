package cl.duoc.zaror.finanzas.service;

import cl.duoc.zaror.finanzas.model.EdicionUsuario;
import cl.duoc.zaror.finanzas.model.Rol;
import cl.duoc.zaror.finanzas.model.Usuario;
import cl.duoc.zaror.finanzas.repository.UsuarioRepository;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Reglas de los usuarios, las mismas que aplica la app. */
@Service
public class UsuarioService {

    private static final String SIN_DIRECTIVA = "Debe existir al menos un usuario de la directiva";

    private final UsuarioRepository repositorio;

    public UsuarioService(UsuarioRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Usuario> listar() {
        return repositorio.findAll().stream()
                .sorted(Comparator.comparing((Usuario u) -> u.getRol().name()).thenComparing(Usuario::getNombre))
                .toList();
    }

    public Usuario obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Usuario " + id + " no encontrado"));
    }

    public Usuario crear(Usuario nuevo) {
        if (repositorio.findByNombreUsuario(nuevo.getNombreUsuario()).isPresent()) {
            throw new ConflictoException("Ese nombre de usuario ya está en uso");
        }
        nuevo.setId(null);
        nuevo.setNombre(nuevo.getNombre().trim());
        return repositorio.save(nuevo);
    }

    public Usuario actualizar(Long id, EdicionUsuario cambios) {
        Usuario actual = obtener(id);
        String nuevaClave = cambios.nuevaClave();
        boolean cambiaClave = nuevaClave != null && !nuevaClave.isBlank();
        if (cambiaClave && nuevaClave.length() < 4) {
            throw new IllegalArgumentException("La clave debe tener al menos 4 caracteres");
        }
        if (actual.getRol() == Rol.DIRECTIVA && cambios.rol() != Rol.DIRECTIVA
                && repositorio.countByRol(Rol.DIRECTIVA) <= 1) {
            throw new ConflictoException(SIN_DIRECTIVA);
        }
        actual.setNombre(cambios.nombre().trim());
        actual.setRol(cambios.rol());
        if (cambiaClave) {
            actual.setClave(nuevaClave);
        }
        return repositorio.save(actual);
    }

    public void eliminar(Long id) {
        Usuario actual = obtener(id);
        if (actual.getRol() == Rol.DIRECTIVA && repositorio.countByRol(Rol.DIRECTIVA) <= 1) {
            throw new ConflictoException(SIN_DIRECTIVA);
        }
        repositorio.delete(actual);
    }

    /** Devuelve el usuario si las credenciales son correctas (la clave distingue mayúsculas). */
    public Optional<Usuario> autenticar(String nombreUsuario, String clave) {
        return repositorio.findByNombreUsuario(nombreUsuario.trim().toLowerCase())
                .filter(u -> u.getClave().equals(clave));
    }
}
