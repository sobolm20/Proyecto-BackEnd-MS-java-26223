package com.techlab.excepciones;

/** La solicitud es válida, pero choca con el estado actual del recurso. */
public class OperacionNoPermitidaException extends RuntimeException {

    public OperacionNoPermitidaException(String mensaje) {
        super(mensaje);
    }
}
