package cl.duoc.zaror.finanzas.controller;

import cl.duoc.zaror.finanzas.model.CambioEstado;
import cl.duoc.zaror.finanzas.model.Reserva;
import cl.duoc.zaror.finanzas.service.ReservaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ReservaController {

    private final ReservaService servicio;

    public ReservaController(ReservaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/reservas")
    public List<Reserva> listar() {
        return servicio.listar();
    }

    @GetMapping("/reservas/{id}")
    public Reserva obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping("/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    public Reserva crear(@Valid @RequestBody Reserva reserva) {
        return servicio.crear(reserva);
    }

    @PutMapping("/reservas/{id}")
    public Reserva actualizar(@PathVariable Long id, @Valid @RequestBody Reserva reserva) {
        return servicio.actualizar(id, reserva);
    }

    @PatchMapping("/reservas/{id}/estado")
    public Reserva cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstado cambio) {
        return servicio.cambiarEstado(id, cambio.estado());
    }

    @DeleteMapping("/reservas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
