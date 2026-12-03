package com.vetcuida.pattern.decorator;

import com.vetcuida.pattern.singleton.ConfiguracionVetCuida;
import java.math.BigDecimal;

/**
 * Componente de con curacion.
 */
public final class ConCuracion extends PrestacionAdicional {

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param base Base
     */
    public ConCuracion(final Prestacion base) {
        super(base);
    }

    /**
     *  Ejecuta la operacion de descripcion.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String descripcion() {
        return base().descripcion() + " + Curacion";
    }

    /**
     *  Ejecuta la operacion de precio.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public BigDecimal precio() {
        return base().precio().add(ConfiguracionVetCuida.getInstance()
                .precioCuracion());
    }
}

