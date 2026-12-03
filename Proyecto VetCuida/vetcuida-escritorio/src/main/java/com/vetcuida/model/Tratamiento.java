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
public final class Tratamiento {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Consulta id.
     */
    private Long consultaId;

    /**
     * Descripcion.
     */
    private String descripcion;

    /**
     * Inicio.
     */
    private LocalDate inicio;

    /**
     * Fin.
     */
    private LocalDate fin;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorConsultaId Valor consulta id
     * @param valorDescripcion Valor descripcion
     * @param valorInicio Valor inicio
     * @param valorFin Valor fin
     * @return resultado de la operacion
     */
    public static Tratamiento paraRegistro1(final Long valorConsultaId, final
            String valorDescripcion, final LocalDate valorInicio, final
            LocalDate valorFin) {
        var r = new Tratamiento();
        r.setConsultaId(valorConsultaId);
        r.setDescripcion(valorDescripcion);
        r.setInicio(valorInicio);
        r.setFin(valorFin);
        return r;
    }
}

