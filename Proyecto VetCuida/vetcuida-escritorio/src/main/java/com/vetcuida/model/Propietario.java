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
public final class Propietario {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Dni.
     */
    private String dni;

    /**
     * Nombres.
     */
    private String nombres;

    /**
     * Telefono.
     */
    private String telefono;

    /**
     * Correo.
     */
    private String correo;

    /**
     * Direccion.
     */
    private String direccion;

    /**
     * Distrito.
     */
    private String distrito;
}

