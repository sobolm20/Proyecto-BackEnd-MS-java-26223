package com.techlab.pedidos;

import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        int id, String cliente, LocalDateTime fecha, EstadoPedido estado,
        List<Linea> lineas, double total) {

    public record Linea(int productoId, String nombreProducto, double precioUnitario,
                        int cantidad, double subtotal) {
    }

    public static PedidoResponse desde(Pedido pedido) {
        List<Linea> lineas = pedido.getLineas().stream()
                .map(l -> new Linea(l.getProductoId(), l.getNombreProducto(),
                        l.getPrecioUnitario(), l.getCantidad(),
                        Math.round(l.calcularSubtotal() * 100.0) / 100.0))
                .toList();
        return new PedidoResponse(pedido.getId(), pedido.getCliente(), pedido.getFecha(),
                pedido.getEstado(), lineas, pedido.calcularTotal());
    }
}
