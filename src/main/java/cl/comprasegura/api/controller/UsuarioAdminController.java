package cl.comprasegura.api.controller;

import cl.comprasegura.api.dto.UsuarioAdminRequest;
import cl.comprasegura.api.dto.UsuarioResponse;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.service.UsuarioAdminService;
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

/** Solo ADMIN. El frontend debe llamar a /api/panel/usuarios (el gateway lo traduce). */
@RestController
@RequestMapping("/api/admin/usuarios")
public class UsuarioAdminController {

    private final UsuarioAdminService usuarioAdminService;

    public UsuarioAdminController(UsuarioAdminService usuarioAdminService) {
        this.usuarioAdminService = usuarioAdminService;
    }

    @GetMapping
    public List<UsuarioResponse> listar(@RequestParam(required = false) Rol rol, UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN);
        return usuarioAdminService.listar(rol);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crear(@Valid @RequestBody UsuarioAdminRequest req, UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN);
        return usuarioAdminService.crear(req);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioAdminRequest req,
                                      UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN);
        return usuarioAdminService.actualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN);
        usuarioAdminService.eliminar(id, usuario.getId());
    }
}
