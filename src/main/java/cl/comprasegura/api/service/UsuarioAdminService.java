package cl.comprasegura.api.service;

import cl.comprasegura.api.dto.UsuarioAdminRequest;
import cl.comprasegura.api.dto.UsuarioResponse;
import cl.comprasegura.api.exception.ApiException;
import cl.comprasegura.api.model.EstadoCuenta;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.model.Usuario;
import cl.comprasegura.api.repository.UsuarioRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CRUD del admin sobre cuentas ADMIN y CLIENTE (las de PROVEEDOR se manejan aparte,
 * con el flujo de aprobar/rechazar que ya existe).
 */
@Service
@Transactional
public class UsuarioAdminService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioAdminService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(Rol rol) {
        List<Usuario> encontrados = usuarioRepository.findAll();
        return encontrados.stream()
                .filter(u -> u.getRol() != Rol.PROVEEDOR) // los proveedores se ven en el otro panel
                .filter(u -> rol == null || u.getRol() == rol)
                .map(UsuarioResponse::de)
                .toList();
    }

    public UsuarioResponse crear(UsuarioAdminRequest req) {
        if (req.rol() == Rol.PROVEEDOR) {
            throw ApiException.badRequest("Las cuentas de proveedor se crean desde el registro de proveedores.");
        }
        String correo = req.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw ApiException.badRequest("Ya existe una cuenta con ese correo.");
        }
        if (req.clave() == null || req.clave().isBlank()) {
            throw ApiException.badRequest("Ingrese una contrasena para la cuenta nueva.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(req.nombre().trim());
        usuario.setCorreo(correo);
        usuario.setRol(req.rol());
        usuario.setClaveHash(passwordEncoder.encode(req.clave()));
        // El admin crea la cuenta directo, no necesita pasar por aprobacion
        usuario.setEstado(EstadoCuenta.APROBADA);

        return UsuarioResponse.de(usuarioRepository.save(usuario));
    }

    public UsuarioResponse actualizar(Long id, UsuarioAdminRequest req) {
        Usuario usuario = buscar(id);
        if (usuario.getRol() == Rol.PROVEEDOR || req.rol() == Rol.PROVEEDOR) {
            throw ApiException.badRequest("Las cuentas de proveedor no se editan desde aqui.");
        }

        String correo = req.correo().trim().toLowerCase();
        if (!correo.equals(usuario.getCorreo()) && usuarioRepository.existsByCorreo(correo)) {
            throw ApiException.badRequest("Ya existe una cuenta con ese correo.");
        }

        usuario.setNombre(req.nombre().trim());
        usuario.setCorreo(correo);
        usuario.setRol(req.rol());
        if (req.clave() != null && !req.clave().isBlank()) {
            usuario.setClaveHash(passwordEncoder.encode(req.clave()));
        }

        return UsuarioResponse.de(usuarioRepository.save(usuario));
    }

    public void eliminar(Long id, Long idQuienElimina) {
        Usuario usuario = buscar(id);
        if (usuario.getRol() == Rol.PROVEEDOR) {
            throw ApiException.badRequest("Las cuentas de proveedor no se eliminan desde aqui.");
        }
        if (usuario.getId().equals(idQuienElimina)) {
            throw ApiException.badRequest("No puede eliminar su propia cuenta.");
        }
        usuarioRepository.delete(usuario);
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("El usuario no existe."));
    }
}
