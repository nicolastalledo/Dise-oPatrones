package com.vetcuida.pattern.decorator;

import java.util.Objects;

/**
 * Componente de prestacion adicional.
 */
public abstract class PrestacionAdicional implements Prestacion {

    /**
     * Base.
     */
    private final Prestacion base;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorBase Valor base
     */
    protected PrestacionAdicional(final Prestacion valorBase) {
        this.base = Objects.requireNonNull(valorBase);
    }

    /**
     * Obtiene la prestacion envuelta sin permitir su sustitucion.
     * @return prestacion original del decorador
     */
    protected final Prestacion base() {
        return base;
    }
}

