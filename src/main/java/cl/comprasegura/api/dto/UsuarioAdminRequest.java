package cl.comprasegura.api.dto;

import cl.comprasegura.api.model.Rol;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Lo usa el admin para crear o editar un usuario ADMIN o CLIENTE. */
public record UsuarioAdminRequest(
        @NotBlank(message = "Ingrese el nombre.")
        @Size(min = 2, max = 100, message = "Debe tener entre 2 y 100 caracteres.") String nombre,

        @NotBlank(message = "Ingrese el correo.")
        @Email(message = "Ingrese un correo valido.") String correo,

        @NotNull(message = "Seleccione un rol.") Rol rol,

        // En creacion es obligatoria; en edicion, si viene vacia, se deja la clave actual
        String clave) {
}
