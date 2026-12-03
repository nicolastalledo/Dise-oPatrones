package com.vetcuida.pattern.decorator;

import java.math.BigDecimal;

/**
 * Componente de prestacion.
 */
public interface Prestacion {

    /**
     * Ejecuta la operacion de descripcion.
     * @return resultado de la operacion
     */
    String descripcion();

    /**
     * Ejecuta la operacion de precio.
     * @return resultado de la operacion
     */
    BigDecimal precio();
}

