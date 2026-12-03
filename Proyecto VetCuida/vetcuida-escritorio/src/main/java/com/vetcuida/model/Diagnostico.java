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
public final class Diagnostico {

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
     * Codigo.
     */
    private String codigo;
}

