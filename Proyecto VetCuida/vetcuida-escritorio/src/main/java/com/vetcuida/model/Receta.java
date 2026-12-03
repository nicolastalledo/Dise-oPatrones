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
public final class Receta {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Consulta id.
     */
    private Long consultaId;

    /**
     * Fecha.
     */
    private LocalDate fecha;

    /**
     * Observaciones.
     */
    private String observaciones;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorConsultaId Valor consulta id
     * @param valorFecha Valor fecha
     * @param valorObservaciones Valor observaciones
     * @return resultado de la operacion
     */
    public static Receta paraRegistro1(final Long valorConsultaId, final
            LocalDate valorFecha, final String valorObservaciones) {
        var r = new Receta();
        r.setConsultaId(valorConsultaId);
        r.setFecha(valorFecha);
        r.setObservaciones(valorObservaciones);
        return r;
    }
}

