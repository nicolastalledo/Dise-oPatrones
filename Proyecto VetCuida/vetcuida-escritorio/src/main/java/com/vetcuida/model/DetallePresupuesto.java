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
public final class DetallePresupuesto {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Presupuesto id.
     */
    private Long presupuestoId;

    /**
     * Servicio id.
     */
    private Long servicioId;

    /**
     * Cantidad.
     */
    private Integer cantidad;

    /**
     * Precio unitario.
     */
    private BigDecimal precioUnitario;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorPresupuestoId Valor presupuesto id
     * @param valorServicioId Valor servicio id
     * @param valorCantidad Valor cantidad
     * @param valorPrecioUnitario Valor precio unitario
     * @return resultado de la operacion
     */
    public static DetallePresupuesto paraRegistro1(final Long
            valorPresupuestoId, final Long valorServicioId, final Integer
            valorCantidad, final BigDecimal valorPrecioUnitario) {
        var r = new DetallePresupuesto();
        r.setPresupuestoId(valorPresupuestoId);
        r.setServicioId(valorServicioId);
        r.setCantidad(valorCantidad);
        r.setPrecioUnitario(valorPrecioUnitario);
        return r;
    }
}

