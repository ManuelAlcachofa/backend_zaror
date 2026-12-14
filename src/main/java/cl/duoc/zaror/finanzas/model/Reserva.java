package cl.duoc.zaror.finanzas.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Solicitud de arriendo de la sede. Se identifica al solicitante por su nombre de usuario
 * (y no por un id) porque los ids de la app y del servidor no coinciden.
 */
@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre de usuario del solicitante es obligatorio")
    private String nombreUsuario;

    @NotBlank(message = "El nombre del solicitante es obligatorio")
    private String vecino;

    @NotBlank(message = "La fecha es obligatoria")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "La fecha debe tener el formato AAAA-MM-DD")
    private String fecha;

    @NotBlank(message = "La hora de inicio es obligatoria")
    @Pattern(regexp = "([01]\\d|2[0-3]):[0-5]\\d", message = "La hora de inicio debe tener el formato HH:mm")
    private String horaInicio;

    @NotBlank(message = "La hora de término es obligatoria")
    @Pattern(regexp = "([01]\\d|2[0-3]):[0-5]\\d", message = "La hora de término debe tener el formato HH:mm")
    private String horaFin;

    @NotBlank(message = "El motivo es obligatorio")
    private String motivo;

    @NotNull(message = "El estado es obligatorio")
    @Enumerated(EnumType.STRING)
    private EstadoReserva estado = EstadoReserva.PENDIENTE;

    public Reserva() {
    }

    public Reserva(String nombreUsuario, String vecino, String fecha, String horaInicio, String horaFin,
                   String motivo, EstadoReserva estado) {
        this.nombreUsuario = nombreUsuario;
        this.vecino = vecino;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.motivo = motivo;
        this.estado = estado;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getVecino() { return vecino; }
    public void setVecino(String vecino) { this.vecino = vecino; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }

    public String getHoraFin() { return horaFin; }
    public void setHoraFin(String horaFin) { this.horaFin = horaFin; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }
}
