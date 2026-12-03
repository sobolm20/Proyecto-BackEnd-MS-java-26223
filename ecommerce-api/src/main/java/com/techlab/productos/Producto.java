package com.techlab.productos;

import com.techlab.excepciones.DatosInvalidosException;
import com.techlab.excepciones.StockInsuficienteException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Clase base. Todas las subclases se guardan en la tabla "productos" (SINGLE_TABLE). */
@Entity
@Table(name = "productos")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", length = 20)
@DiscriminatorValue("PRODUCTO")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false)
    private double precio;

    @Column(nullable = false)
    private int stock;

    /** Baja lógica: los pedidos anteriores siguen apuntando al producto. */
    @Column(nullable = false)
    private boolean activo = true;

    protected Producto() {
        // Requerido por JPA
    }

    public Producto(String nombre, double precio, int stock) {
        setNombre(nombre);
        setPrecio(precio);
        setStock(stock);
    }

    // ----- Métodos polimórficos: las subclases los redefinen -----

    public TipoProducto getTipo() {
        return TipoProducto.PRODUCTO;
    }

    public boolean estaDisponibleParaVenta() {
        return activo && stock > 0;
    }

    public String getDescripcion() {
        return nombre;
    }

    public Double getVolumenLitros() {
        return null;
    }

    public LocalDate getFechaVencimiento() {
        return null;
    }

    /** Valida y asigna los atributos propios de cada tipo de producto. */
    public void actualizarAtributosEspecificos(Double volumenLitros, LocalDate fechaVencimiento) {
        if (volumenLitros != null || fechaVencimiento != null) {
            throw new DatosInvalidosException(
                    "Un producto de tipo PRODUCTO no admite volumenLitros ni fechaVencimiento");
        }
    }

    // ----- Lógica de stock -----

    public boolean hayStock(int cantidad) {
        return cantidad > 0 && cantidad <= stock;
    }

    public void descontarStock(int cantidad) {
        validarCantidad(cantidad);
        if (!hayStock(cantidad)) {
            throw new StockInsuficienteException(id, nombre, stock, cantidad);
        }
        stock -= cantidad;
    }

    public void reponerStock(int cantidad) {
        validarCantidad(cantidad);
        if (cantidad > Integer.MAX_VALUE - stock) {
            throw new DatosInvalidosException("El stock resultante es demasiado grande");
        }
        stock += cantidad;
    }

    private void validarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new DatosInvalidosException("La cantidad debe ser mayor a cero");
        }
    }

    public void darDeBaja() {
        activo = false;
    }

    // ----- Getters y setters -----

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public boolean isActivo() { return activo; }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 100) {
            throw new DatosInvalidosException("El nombre es obligatorio y admite hasta 100 caracteres");
        }
        this.nombre = nombre.trim();
    }

    public void setPrecio(double precio) {
        if (!Double.isFinite(precio) || precio <= 0) {
            throw new DatosInvalidosException("El precio debe ser un número mayor a cero");
        }
        this.precio = precio;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new DatosInvalidosException("El stock no puede ser negativo");
        }
        this.stock = stock;
    }
}
