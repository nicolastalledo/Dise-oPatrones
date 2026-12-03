package com.vetcuida.model;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad de dominio. Lombok genera acceso a campos y constructor vacio.
 */
@Getter
@Setter
@NoArgsConstructor
public final class PlanMembresia {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Nombre utilizado para identificar el registro.
     */
    private String nombre;

    /**
     * Descuento.
     */
    private BigDecimal descuento;

    /**
     * Prioridad.
     */
    private Integer prioridad;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorNombre Valor nombre
     * @param valorDescuento Valor descuento
     * @param valorPrioridad Valor prioridad
     * @return resultado de la operacion
     */
    public static PlanMembresia paraRegistro1(final String valorNombre, final
            BigDecimal valorDescuento, final Integer valorPrioridad) {
        var r = new PlanMembresia();
        r.setNombre(valorNombre);
        r.setDescuento(valorDescuento);
        r.setPrioridad(valorPrioridad);
        return r;
    }
}

