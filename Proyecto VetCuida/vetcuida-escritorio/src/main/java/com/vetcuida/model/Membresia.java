package com.vetcuida.model;

import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad de dominio. Lombok genera acceso a campos y constructor vacio.
 */
@Getter
@Setter
@NoArgsConstructor
public final class Membresia {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Propietario id.
     */
    private Long propietarioId;

    /**
     * Plan id.
     */
    private Long planId;

    /**
     * Inicio.
     */
    private LocalDate inicio;

    /**
     * Vencimiento.
     */
    private LocalDate vencimiento;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorPropietarioId Valor propietario id
     * @param valorPlanId Valor plan id
     * @param valorInicio Valor inicio
     * @param valorVencimiento Valor vencimiento
     * @return resultado de la operacion
     */
    public static Membresia paraRegistro1(final Long valorPropietarioId, final
            Long valorPlanId, final LocalDate valorInicio, final LocalDate
            valorVencimiento) {
        var r = new Membresia();
        r.setPropietarioId(valorPropietarioId);
        r.setPlanId(valorPlanId);
        r.setInicio(valorInicio);
        r.setVencimiento(valorVencimiento);
        return r;
    }
}

