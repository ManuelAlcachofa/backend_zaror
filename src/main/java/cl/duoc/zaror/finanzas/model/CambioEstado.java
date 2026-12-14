package cl.duoc.zaror.finanzas.model;

import jakarta.validation.constraints.NotNull;

/** Cuerpo de PATCH /api/reservas/{id}/estado. */
public record CambioEstado(@NotNull(message = "El estado es obligatorio") EstadoReserva estado) {
}
