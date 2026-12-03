package com.vetcuida.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Componente de historial membresia.
 */
@Getter
@Setter
@NoArgsConstructor
public final class HistorialMembresia {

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
     * Registrada.
     */
    private LocalDateTime registrada;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorPropietarioId Valor propietario id
     * @param valorPlanId Valor plan id
     * @param valorInicio Valor inicio
     * @param valorVencimiento Valor vencimiento
     * @param valorRegistrada Valor registrada
     * @return resultado de la operacion
     */
    public static HistorialMembresia paraRegistro1(final Long
            valorPropietarioId, final Long valorPlanId, final LocalDate
            valorInicio, final LocalDate valorVencimiento, final LocalDateTime
            valorRegistrada) {
        var r = new HistorialMembresia();
        r.setPropietarioId(valorPropietarioId);
        r.setPlanId(valorPlanId);
        r.setInicio(valorInicio);
        r.setVencimiento(valorVencimiento);
        r.setRegistrada(valorRegistrada);
        return r;
    }
}

