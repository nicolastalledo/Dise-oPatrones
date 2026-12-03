package com.vetcuida.model;

import java.math.BigDecimal;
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
public final class Presupuesto {

    /**
     * Descripcion.
     */
    private String descripcion;

    /**
     * Subtotal.
     */
    private BigDecimal subtotal;

    /**
     * Descuento.
     */
    private BigDecimal descuento;

    /**
     * Estado.
     */
    private String estado;

    /**
     * Motivo anulacion.
     */
    private String motivoAnulacion;

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Propietario id.
     */
    private Long propietarioId;

    /**
     * Mascota id.
     */
    private Long mascotaId;

    /**
     * Fecha.
     */
    private LocalDate fecha;

    /**
     * Total.
     */
    private BigDecimal total;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorPropietarioId Valor propietario id
     * @param valorMascotaId Valor mascota id
     * @param valorFecha Valor fecha
     * @param valorTotal Valor total
     * @param valorDescripcion Valor descripcion
     * @param valorSubtotal Valor subtotal
     * @param valorDescuento Valor descuento
     * @return resultado de la operacion
     */
    public static Presupuesto paraRegistro1(final Long valorPropietarioId,
            final Long valorMascotaId, final LocalDate valorFecha, final
            BigDecimal valorTotal, final String valorDescripcion, final
            BigDecimal valorSubtotal, final BigDecimal valorDescuento) {
        var r = new Presupuesto();
        r.setPropietarioId(valorPropietarioId);
        r.setMascotaId(valorMascotaId);
        r.setFecha(valorFecha);
        r.setTotal(valorTotal);
        r.setDescripcion(valorDescripcion);
        r.setSubtotal(valorSubtotal);
        r.setDescuento(valorDescuento);
        return r;
    }
}

