package cl.comprasegura.api.controller;

import cl.comprasegura.api.dto.DevolucionRequest;
import cl.comprasegura.api.dto.DevolucionResponse;
import cl.comprasegura.api.model.EstadoDevolucion;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.service.DevolucionService;
import cl.comprasegura.api.web.UsuarioActual;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** El frontend debe llamar a /api/soporte/devoluciones (el gateway lo traduce). */
@RestController
@RequestMapping("/api/devoluciones")
public class DevolucionController {

    private final DevolucionService devolucionService;

    public DevolucionController(DevolucionService devolucionService) {
        this.devolucionService = devolucionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DevolucionResponse solicitar(@Valid @RequestBody DevolucionRequest req, UsuarioActual usuario) {
        return devolucionService.solicitar(req, usuario);
    }

    /** Admin ve todas (filtro opcional ?estado=); cliente ve solo las suyas. */
    @GetMapping
    public List<DevolucionResponse> listar(@RequestParam(required = false) EstadoDevolucion estado,
                                           UsuarioActual usuario) {
        return devolucionService.listar(estado, usuario);
    }

    @PutMapping("/{id}/aprobar")
    public DevolucionResponse aprobar(@PathVariable Long id, UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN);
        return devolucionService.aprobar(id);
    }

    @PutMapping("/{id}/rechazar")
    public DevolucionResponse rechazar(@PathVariable Long id, UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN);
        return devolucionService.rechazar(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@PathVariable Long id, UsuarioActual usuario) {
        devolucionService.cancelar(id, usuario);
    }
}
