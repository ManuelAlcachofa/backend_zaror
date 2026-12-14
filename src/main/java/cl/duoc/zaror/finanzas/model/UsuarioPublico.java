package cl.duoc.zaror.finanzas.model;

/** Lo que devuelve el login: los datos del usuario sin la clave. */
public record UsuarioPublico(Long id, String nombreUsuario, String nombre, Rol rol) {

    public static UsuarioPublico de(Usuario u) {
        return new UsuarioPublico(u.getId(), u.getNombreUsuario(), u.getNombre(), u.getRol());
    }
}
