package com.techlab.pedidos;

import jakarta.validation.constraints.NotNull;

public record CambioEstadoRequest(@NotNull(message = "El estado es obligatorio") EstadoPedido estado) {
}
