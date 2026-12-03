package com.techlab.pedidos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemRequest(
        @NotNull(message = "productoId es obligatorio")
        @Positive(message = "productoId debe ser positivo") Integer productoId,
        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a cero") Integer cantidad) {
}
