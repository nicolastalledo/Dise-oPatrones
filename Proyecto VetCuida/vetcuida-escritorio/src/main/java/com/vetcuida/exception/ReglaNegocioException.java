package com.vetcuida.exception;

/**
 * Componente de regla negocio exception.
 */
public final class ReglaNegocioException extends RuntimeException {

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param mensaje Mensaje
     */
    public ReglaNegocioException(final String mensaje) {
        super(mensaje);
    }
}

