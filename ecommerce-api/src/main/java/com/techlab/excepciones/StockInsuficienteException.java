package com.techlab.excepciones;

/** Al ser RuntimeException, provoca el rollback de la transacción en curso. */
public class StockInsuficienteException extends RuntimeException {

    private final int productoId;
    private final int disponible;
    private final int solicitado;

    public StockInsuficienteException(int productoId, String nombre, int disponible, int solicitado) {
        super("Stock insuficiente para '" + nombre + "': disponible " + disponible
                + ", solicitado " + solicitado);
        this.productoId = productoId;
        this.disponible = disponible;
        this.solicitado = solicitado;
    }

    public int getProductoId() { return productoId; }
    public int getDisponible() { return disponible; }
    public int getSolicitado() { return solicitado; }
}
