package cl.comprasegura.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DevolucionRequest(
        @NotNull(message = "Indique el producto del pedido.") Long pedidoItemId,

        @NotNull(message = "Ingrese la cantidad a devolver.")
        @Min(value = 1, message = "La cantidad debe ser al menos 1.") Integer cantidad,

        @NotBlank(message = "Ingrese el motivo de la devolucion.")
        @Size(max = 255, message = "No puede superar los 255 caracteres.") String motivo) {
}
