package cl.duoc.zaror.finanzas.config;

import cl.duoc.zaror.finanzas.model.Movimiento;
import cl.duoc.zaror.finanzas.model.TipoMovimiento;
import cl.duoc.zaror.finanzas.repository.MovimientoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Carga movimientos FICTICIOS la primera vez que se enciende el servicio (base vacía). */
@Component
@ConditionalOnProperty(name = "zaror.datos-iniciales", havingValue = "true", matchIfMissing = true)
public class DatosIniciales implements CommandLineRunner {

    private final MovimientoRepository repositorio;

    public DatosIniciales(MovimientoRepository repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public void run(String... args) {
        if (repositorio.count() > 0) {
            return;
        }
        repositorio.save(new Movimiento(TipoMovimiento.INGRESO, "Arriendo sede 05-12", 40000, "2026-12-05"));
        repositorio.save(new Movimiento(TipoMovimiento.GASTO, "Cuenta de luz", 18500, "2026-11-03"));
        repositorio.save(new Movimiento(TipoMovimiento.GASTO, "Cuenta de agua", 12300, "2026-11-04"));
    }
}
