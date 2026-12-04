package cl.duoc.zaror.finanzas.service;

import cl.duoc.zaror.finanzas.model.Movimiento;
import cl.duoc.zaror.finanzas.model.Resumen;
import cl.duoc.zaror.finanzas.model.TipoMovimiento;
import cl.duoc.zaror.finanzas.repository.MovimientoRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

/** Reglas de negocio de las finanzas; el controlador solo traduce HTTP. */
@Service
public class MovimientoService {

    private final MovimientoRepository repositorio;

    public MovimientoService(MovimientoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Movimiento> listar() {
        return repositorio.findAllByOrderByFechaDescIdDesc();
    }

    public Movimiento obtener(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Movimiento " + id + " no encontrado"));
    }

    public Movimiento crear(Movimiento nuevo) {
        nuevo.setId(null); // el id lo asigna la base de datos
        nuevo.setConcepto(nuevo.getConcepto().trim());
        return repositorio.save(nuevo);
    }

    public Movimiento actualizar(Long id, Movimiento cambios) {
        Movimiento existente = obtener(id);
        existente.setTipo(cambios.getTipo());
        existente.setConcepto(cambios.getConcepto().trim());
        existente.setMonto(cambios.getMonto());
        existente.setFecha(cambios.getFecha());
        return repositorio.save(existente);
    }

    public void eliminar(Long id) {
        repositorio.delete(obtener(id));
    }

    public Resumen resumen() {
        long ingresos = 0;
        long gastos = 0;
        for (Movimiento m : repositorio.findAll()) {
            if (m.getTipo() == TipoMovimiento.INGRESO) {
                ingresos += m.getMonto();
            } else {
                gastos += m.getMonto();
            }
        }
        return new Resumen(ingresos, gastos, ingresos - gastos);
    }
}
