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
public final class Vacuna {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Nombre utilizado para identificar el registro.
     */
    private String nombre;

    /**
     * Especie.
     */
    private String especie;

    /**
     * Descripcion.
     */
    private String descripcion;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorNombre Valor nombre
     * @param valorEspecie Valor especie
     * @return resultado de la operacion
     */
    public static Vacuna paraRegistro1(final String valorNombre, final String
            valorEspecie) {
        var r = new Vacuna();
        r.setNombre(valorNombre);
        r.setEspecie(valorEspecie);
        return r;
    }
}

