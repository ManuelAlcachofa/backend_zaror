package cl.duoc.zaror.finanzas.repository;

import cl.duoc.zaror.finanzas.model.Movimiento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    /** Del más reciente al más antiguo, igual que la lista de la app. */
    List<Movimiento> findAllByOrderByFechaDescIdDesc();
}
