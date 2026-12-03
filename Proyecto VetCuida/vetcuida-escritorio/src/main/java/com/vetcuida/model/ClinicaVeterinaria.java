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
public final class ClinicaVeterinaria {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Nombre utilizado para identificar el registro.
     */
    private String nombre;

    /**
     * Ruc.
     */
    private String ruc;

    /**
     * Direccion.
     */
    private String direccion;
}

