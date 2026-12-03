package com.techlab.productos;

import com.techlab.excepciones.DatosInvalidosException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("COMIDA")
public class Comida extends Producto {

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    protected Comida() {
    }

    public Comida(String nombre, double precio, int stock, LocalDate fechaVencimiento) {
        super(nombre, precio, stock);
        actualizarAtributosEspecificos(null, fechaVencimiento);
    }

    @Override
    public TipoProducto getTipo() {
        return TipoProducto.COMIDA;
    }

    /** Además de las reglas generales, una comida vencida no se puede vender. */
    @Override
    public boolean estaDisponibleParaVenta() {
        return super.estaDisponibleParaVenta() && !fechaVencimiento.isBefore(LocalDate.now());
    }

    @Override
    public String getDescripcion() {
        return getNombre() + " (vence " + fechaVencimiento + ")";
    }

    @Override
    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    /** Se admite una fecha pasada para poder editar productos que ya vencieron. */
    @Override
    public void actualizarAtributosEspecificos(Double volumenLitros, LocalDate fecha) {
        if (fecha == null) {
            throw new DatosInvalidosException("Una comida requiere fechaVencimiento");
        }
        if (volumenLitros != null) {
            throw new DatosInvalidosException("Una comida no admite volumenLitros");
        }
        this.fechaVencimiento = fecha;
    }
}
