package com.techlab.pedidos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PedidoRequest(
        @NotBlank(message = "El cliente es obligatorio")
        @Size(max = 100, message = "El cliente admite hasta 100 caracteres") String cliente,
        @NotEmpty(message = "El pedido debe tener al menos un producto")
        List<@NotNull(message = "Los items no pueden ser nulos") @Valid ItemRequest> items) {
}
