package com.vetcuida.dto;

import java.math.BigDecimal;

/**
 * Datos inmutables de cotizacion.
 * @param descripcion Descripcion
 * @param subtotal Subtotal
 * @param descuento Descuento
 * @param total Total
 */
public record Cotizacion(String descripcion, BigDecimal subtotal, BigDecimal
        descuento, BigDecimal total) {
}

