package com.techlab.pedidos;

import com.techlab.excepciones.DatosInvalidosException;
import com.techlab.productos.Producto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "lineas_pedido")
public class LineaPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    /** Solo lectura: permite conocer el ID sin cargar el producto antes de bloquearlo. */
    @Column(name = "producto_id", insertable = false, updatable = false)
    private int productoId;

    /** Copia histórica: no cambia si luego se edita el producto. */
    @Column(name = "nombre_producto", nullable = false, length = 100)
    private String nombreProducto;

    @Column(name = "precio_unitario", nullable = false)
    private double precioUnitario;

    @Column(nullable = false)
    private int cantidad;

    protected LineaPedido() {
    }

    public LineaPedido(Producto producto, int cantidad) {
        if (producto == null || cantidad <= 0) {
            throw new DatosInvalidosException("La línea requiere un producto y una cantidad mayor a cero");
        }
        this.producto = producto;
        this.productoId = producto.getId();
        this.nombreProducto = producto.getNombre();
        this.precioUnitario = producto.getPrecio();
        this.cantidad = cantidad;
    }

    public double calcularSubtotal() {
        return precioUnitario * cantidad;
    }

    void asignarPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public int getId() { return id; }
    public Producto getProducto() { return producto; }
    public int getProductoId() { return productoId; }
    public String getNombreProducto() { return nombreProducto; }
    public double getPrecioUnitario() { return precioUnitario; }
    public int getCantidad() { return cantidad; }
}
