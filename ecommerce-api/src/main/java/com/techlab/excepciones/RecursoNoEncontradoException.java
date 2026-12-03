package com.techlab.excepciones;

public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String recurso, int id) {
        super("No existe " + recurso + " con id " + id);
    }
}
