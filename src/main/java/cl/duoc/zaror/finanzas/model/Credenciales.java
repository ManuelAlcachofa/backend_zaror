package cl.duoc.zaror.finanzas.model;

import jakarta.validation.constraints.NotBlank;

/** Cuerpo de POST /api/login. */
public record Credenciales(
        @NotBlank(message = "El nombre de usuario es obligatorio") String nombreUsuario,
        @NotBlank(message = "La clave es obligatoria") String clave) {
}
