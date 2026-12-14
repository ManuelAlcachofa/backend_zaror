package cl.duoc.zaror.finanzas.config;

import cl.duoc.zaror.finanzas.model.EstadoReserva;
import cl.duoc.zaror.finanzas.model.Movimiento;
import cl.duoc.zaror.finanzas.model.Reserva;
import cl.duoc.zaror.finanzas.model.Rol;
import cl.duoc.zaror.finanzas.model.TipoMovimiento;
import cl.duoc.zaror.finanzas.model.Usuario;
import cl.duoc.zaror.finanzas.repository.MovimientoRepository;
import cl.duoc.zaror.finanzas.repository.ReservaRepository;
import cl.duoc.zaror.finanzas.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Carga usuarios, reservas y movimientos FICTICIOS cuando las tablas están vacías. */
@Component
@ConditionalOnProperty(name = "zaror.datos-iniciales", havingValue = "true", matchIfMissing = true)
public class DatosIniciales implements CommandLineRunner {

    private final MovimientoRepository movimientos;
    private final UsuarioRepository usuarios;
    private final ReservaRepository reservas;

    public DatosIniciales(MovimientoRepository movimientos, UsuarioRepository usuarios, ReservaRepository reservas) {
        this.movimientos = movimientos;
        this.usuarios = usuarios;
        this.reservas = reservas;
    }

    /** Son los mismos datos de ejemplo de la app, por eso la primera sincronización no encuentra diferencias. */
    @Override
    public void run(String... args) {
        if (usuarios.count() == 0) {
            usuarios.save(new Usuario("vecina1", "1234", "Vecina Demo 1", Rol.VECINO));
            usuarios.save(new Usuario("vecino2", "1234", "Vecino Demo 2", Rol.VECINO));
            usuarios.save(new Usuario("secretaria", "1234", "Secretaría Demo", Rol.DIRECTIVA));
            usuarios.save(new Usuario("tesorero", "1234", "Tesorería Demo", Rol.TESORERIA));
        }
        if (reservas.count() == 0) {
            reservas.save(new Reserva("vecina1", "Vecina Demo 1", "2026-12-05", "15:00", "20:00",
                    "Cumpleaños", EstadoReserva.CONFIRMADA));
            reservas.save(new Reserva("vecino2", "Vecino Demo 2", "2026-12-12", "10:00", "14:00",
                    "Reunión de comité", EstadoReserva.PENDIENTE));
        }
        if (movimientos.count() == 0) {
            movimientos.save(new Movimiento(TipoMovimiento.INGRESO, "Arriendo sede 05-12", 40000, "2026-12-05"));
            movimientos.save(new Movimiento(TipoMovimiento.GASTO, "Cuenta de luz", 18500, "2026-11-03"));
            movimientos.save(new Movimiento(TipoMovimiento.GASTO, "Cuenta de agua", 12300, "2026-11-04"));
        }
    }
}
