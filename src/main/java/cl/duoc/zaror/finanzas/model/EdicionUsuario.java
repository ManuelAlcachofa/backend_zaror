package cl.duoc.zaror.finanzas.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Cuerpo de PUT /api/usuarios/{id}. Si nuevaClave viene vacía, se mantiene la clave actual. */
public record EdicionUsuario(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotNull(message = "El rol es obligatorio") Rol rol,
        String nuevaClave) {
}
