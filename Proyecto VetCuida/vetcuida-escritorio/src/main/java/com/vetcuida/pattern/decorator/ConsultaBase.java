package com.vetcuida.pattern.decorator;

import com.vetcuida.pattern.singleton.ConfiguracionVetCuida;
import java.math.BigDecimal;

/**
 * Componente de consulta base.
 */
public final class ConsultaBase implements Prestacion {

    /**
     *  Ejecuta la operacion de descripcion.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String descripcion() {
        return "Consulta general";
    }

    /**
     *  Ejecuta la operacion de precio.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public BigDecimal precio() {
        return ConfiguracionVetCuida.getInstance().precioConsulta();
    }
}

