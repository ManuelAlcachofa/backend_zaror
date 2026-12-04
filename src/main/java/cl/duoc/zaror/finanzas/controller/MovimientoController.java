package cl.duoc.zaror.finanzas.controller;

import cl.duoc.zaror.finanzas.model.Movimiento;
import cl.duoc.zaror.finanzas.model.Resumen;
import cl.duoc.zaror.finanzas.service.MovimientoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MovimientoController {

    private final MovimientoService servicio;

    public MovimientoController(MovimientoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/movimientos")
    public List<Movimiento> listar() {
        return servicio.listar();
    }

    @GetMapping("/movimientos/{id}")
    public Movimiento obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping("/movimientos")
    @ResponseStatus(HttpStatus.CREATED)
    public Movimiento crear(@Valid @RequestBody Movimiento movimiento) {
        return servicio.crear(movimiento);
    }

    @PutMapping("/movimientos/{id}")
    public Movimiento actualizar(@PathVariable Long id, @Valid @RequestBody Movimiento movimiento) {
        return servicio.actualizar(id, movimiento);
    }

    @DeleteMapping("/movimientos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }

    @GetMapping("/resumen")
    public Resumen resumen() {
        return servicio.resumen();
    }
}
