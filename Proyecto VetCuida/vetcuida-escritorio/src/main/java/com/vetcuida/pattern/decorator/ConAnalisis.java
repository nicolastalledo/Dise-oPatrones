package com.vetcuida.pattern.decorator;

import com.vetcuida.pattern.singleton.ConfiguracionVetCuida;
import java.math.BigDecimal;

/**
 * Componente de con analisis.
 */
public final class ConAnalisis extends PrestacionAdicional {

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param base Base
     */
    public ConAnalisis(final Prestacion base) {
        super(base);
    }

    /**
     *  Ejecuta la operacion de descripcion.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String descripcion() {
        return base().descripcion() + " + Analisis de laboratorio";
    }

    /**
     *  Ejecuta la operacion de precio.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public BigDecimal precio() {
        return base().precio().add(ConfiguracionVetCuida.getInstance()
                .precioAnalisis());
    }
}

