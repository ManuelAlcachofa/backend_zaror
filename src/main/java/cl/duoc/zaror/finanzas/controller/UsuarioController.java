package cl.duoc.zaror.finanzas.controller;

import cl.duoc.zaror.finanzas.model.Credenciales;
import cl.duoc.zaror.finanzas.model.EdicionUsuario;
import cl.duoc.zaror.finanzas.model.Usuario;
import cl.duoc.zaror.finanzas.model.UsuarioPublico;
import cl.duoc.zaror.finanzas.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
public class UsuarioController {

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    @GetMapping("/usuarios")
    public List<Usuario> listar() {
        return servicio.listar();
    }

    @GetMapping("/usuarios/{id}")
    public Usuario obtener(@PathVariable Long id) {
        return servicio.obtener(id);
    }

    @PostMapping("/usuarios")
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario crear(@Valid @RequestBody Usuario usuario) {
        return servicio.crear(usuario);
    }

    @PutMapping("/usuarios/{id}")
    public Usuario actualizar(@PathVariable Long id, @Valid @RequestBody EdicionUsuario cambios) {
        return servicio.actualizar(id, cambios);
    }

    @DeleteMapping("/usuarios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }

    /** 200 con los datos del usuario (sin clave) o 401 si las credenciales no coinciden. */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody Credenciales credenciales) {
        return servicio.autenticar(credenciales.nombreUsuario(), credenciales.clave())
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(UsuarioPublico.de(u)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Usuario o contraseña incorrectos")));
    }
}
