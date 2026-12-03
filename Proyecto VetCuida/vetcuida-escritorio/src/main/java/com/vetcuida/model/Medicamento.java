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
public final class Medicamento {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Nombre utilizado para identificar el registro.
     */
    private String nombre;

    /**
     * Presentacion.
     */
    private String presentacion;

    /**
     * Concentracion.
     */
    private String concentracion;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorNombre Valor nombre
     * @param valorPresentacion Valor presentacion
     * @param valorConcentracion Valor concentracion
     * @return resultado de la operacion
     */
    public static Medicamento paraRegistro1(final String valorNombre, final
            String valorPresentacion, final String valorConcentracion) {
        var r = new Medicamento();
        r.setNombre(valorNombre);
        r.setPresentacion(valorPresentacion);
        r.setConcentracion(valorConcentracion);
        return r;
    }
}

