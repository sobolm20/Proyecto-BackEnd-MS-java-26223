package com.techlab.productos;

import jakarta.validation.constraints.NotNull;

/** Un ajuste positivo repone stock; uno negativo lo descuenta. */
public record AjusteStockRequest(@NotNull(message = "El ajuste es obligatorio") Integer ajuste) {
}
