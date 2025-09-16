package com.app.back;

public class EdadInvalidaException extends Exception { //Exception personalizada heredada de exception
    public EdadInvalidaException(String mensaje) {
        super(mensaje);
    }
}
