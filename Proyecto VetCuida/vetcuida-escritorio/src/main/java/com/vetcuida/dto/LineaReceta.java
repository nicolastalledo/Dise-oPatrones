package com.vetcuida.dto;

/**
 * Datos inmutables de linea receta.
 * @param medicamento Medicamento
 * @param dosis Dosis
 * @param frecuencia Frecuencia
 * @param duracion Duracion
 */
public record LineaReceta(long medicamento, String dosis, String frecuencia,
        String duracion) {
}

