package com.techlab.productos;

import java.time.LocalDate;

public record ProductoResponse(
        int id, TipoProducto tipo, String nombre, String descripcion, double precio, int stock,
        boolean disponible, Double volumenLitros, LocalDate fechaVencimiento) {

    /** Gracias al polimorfismo no hace falta ningún instanceof. */
    public static ProductoResponse desde(Producto p) {
        return new ProductoResponse(p.getId(), p.getTipo(), p.getNombre(), p.getDescripcion(),
                p.getPrecio(), p.getStock(), p.estaDisponibleParaVenta(),
                p.getVolumenLitros(), p.getFechaVencimiento());
    }
}
