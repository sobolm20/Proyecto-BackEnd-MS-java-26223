package com.techlab.productos;

import com.techlab.excepciones.DatosInvalidosException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("BEBIDA")
public class Bebida extends Producto {

    @Column(name = "volumen_litros")
    private Double volumenLitros;

    protected Bebida() {
    }

    public Bebida(String nombre, double precio, int stock, Double volumenLitros) {
        super(nombre, precio, stock);
        actualizarAtributosEspecificos(volumenLitros, null);
    }

    @Override
    public TipoProducto getTipo() {
        return TipoProducto.BEBIDA;
    }

    @Override
    public String getDescripcion() {
        return getNombre() + " (" + volumenLitros + " L)";
    }

    @Override
    public Double getVolumenLitros() {
        return volumenLitros;
    }

    @Override
    public void actualizarAtributosEspecificos(Double volumen, LocalDate fechaVencimiento) {
        if (volumen == null || !Double.isFinite(volumen) || volumen <= 0) {
            throw new DatosInvalidosException("Una bebida requiere volumenLitros mayor a cero");
        }
        if (fechaVencimiento != null) {
            throw new DatosInvalidosException("Una bebida no admite fechaVencimiento");
        }
        this.volumenLitros = volumen;
    }
}
