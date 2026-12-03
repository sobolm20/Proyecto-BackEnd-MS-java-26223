package com.techlab.pedidos;

import com.techlab.excepciones.DatosInvalidosException;
import com.techlab.excepciones.OperacionNoPermitidaException;
import com.techlab.excepciones.RecursoNoEncontradoException;
import com.techlab.productos.Producto;
import com.techlab.productos.ProductoRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Transactional(readOnly = true)
public class PedidoService {

    private final PedidoRepository pedidos;
    private final ProductoRepository productos;

    public PedidoService(PedidoRepository pedidos, ProductoRepository productos) {
        this.pedidos = pedidos;
        this.productos = productos;
    }

    public List<PedidoResponse> listar() {
        return pedidos.findAllByOrderById().stream().map(PedidoResponse::desde).toList();
    }

    public PedidoResponse buscar(int id) {
        return pedidos.findById(id)
                .map(PedidoResponse::desde)
                .orElseThrow(() -> new RecursoNoEncontradoException("un pedido", id));
    }

    /** Operación atómica: si falla un producto, no se descuenta el stock de ninguno. */
    @Transactional
    public PedidoResponse crear(@NotNull @Valid PedidoRequest datos) {
        Pedido pedido = new Pedido(datos.cliente());

        for (Map.Entry<Integer, Integer> item : agrupar(datos.items()).entrySet()) {
            Producto producto = bloquearProducto(item.getKey());
            if (!producto.isActivo()) {
                throw new RecursoNoEncontradoException("un producto", item.getKey());
            }
            int cantidad = item.getValue();
            // Un producto sin stock se informa como StockInsuficienteException (en descontarStock).
            if (producto.getStock() > 0 && !producto.estaDisponibleParaVenta()) {
                throw new OperacionNoPermitidaException(
                        "'" + producto.getNombre() + "' no está disponible para la venta (vencido)");
            }
            producto.descontarStock(cantidad);
            pedido.agregarLinea(new LineaPedido(producto, cantidad));
        }
        return PedidoResponse.desde(pedidos.save(pedido));
    }

    @Transactional
    public PedidoResponse cambiarEstado(int id, @NotNull EstadoPedido nuevo) {
        Pedido pedido = pedidos.buscarParaActualizar(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("un pedido", id));
        pedido.cambiarEstado(nuevo);

        if (nuevo == EstadoPedido.CANCELADO) {
            // TreeMap: los productos se bloquean siempre en orden de ID para reducir deadlocks.
            Map<Integer, Integer> aReponer = new TreeMap<>();
            for (LineaPedido linea : pedido.getLineas()) {
                aReponer.merge(linea.getProductoId(), linea.getCantidad(), Integer::sum);
            }
            aReponer.forEach((productoId, cantidad) ->
                    bloquearProducto(productoId).reponerStock(cantidad));
        }
        return PedidoResponse.desde(pedido);
    }

    /** Une las líneas repetidas: Map<ID de producto, cantidad total>. */
    private Map<Integer, Integer> agrupar(List<ItemRequest> items) {
        Map<Integer, Integer> cantidades = new TreeMap<>();
        for (ItemRequest item : items) {
            try {
                cantidades.merge(item.productoId(), item.cantidad(), Math::addExact);
            } catch (ArithmeticException e) {
                throw new DatosInvalidosException("La cantidad total es demasiado grande");
            }
        }
        return cantidades;
    }

    private Producto bloquearProducto(int id) {
        return productos.buscarParaActualizar(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("un producto", id));
    }
}
