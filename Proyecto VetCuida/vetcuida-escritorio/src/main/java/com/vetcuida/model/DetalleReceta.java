package com.vetcuida.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad de dominio. Lombok genera acceso a campos y constructor vacio.
 */
@Getter
@Setter
@NoArgsConstructor
public final class DetalleReceta {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Receta id.
     */
    private Long recetaId;

    /**
     * Medicamento id.
     */
    private Long medicamentoId;

    /**
     * Dosis.
     */
    private String dosis;

    /**
     * Frecuencia.
     */
    private String frecuencia;

    /**
     * Duracion.
     */
    private String duracion;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorRecetaId Valor receta id
     * @param valorMedicamentoId Valor medicamento id
     * @param valorDosis Valor dosis
     * @param valorFrecuencia Valor frecuencia
     * @param valorDuracion Valor duracion
     * @return resultado de la operacion
     */
    public static DetalleReceta paraRegistro1(final Long valorRecetaId, final
            Long valorMedicamentoId, final String valorDosis, final String
            valorFrecuencia, final String valorDuracion) {
        var r = new DetalleReceta();
        r.setRecetaId(valorRecetaId);
        r.setMedicamentoId(valorMedicamentoId);
        r.setDosis(valorDosis);
        r.setFrecuencia(valorFrecuencia);
        r.setDuracion(valorDuracion);
        return r;
    }
}

