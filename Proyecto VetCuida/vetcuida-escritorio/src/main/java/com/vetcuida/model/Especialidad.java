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
public final class Especialidad {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Nombre utilizado para identificar el registro.
     */
    private String nombre;

    /**
     * Descripcion.
     */
    private String descripcion;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorNombre Valor nombre
     * @param valorDescripcion Valor descripcion
     * @return resultado de la operacion
     */
    public static Especialidad paraRegistro1(final String valorNombre, final
            String valorDescripcion) {
        var r = new Especialidad();
        r.setNombre(valorNombre);
        r.setDescripcion(valorDescripcion);
        return r;
    }
}

