package com.vetcuida.model;

import com.vetcuida.exception.ReglaNegocioException;
import java.util.Locale;

/**
 * Operaciones permitidas de agenda; las transiciones las decide State.
 */
public enum AccionCita {

    /**
     * Opcion confirmar.
     */
    CONFIRMAR,
    /**
     * Opcion cancelar.
     */
    CANCELAR,
    /**
     * Opcion atender.
     */
    ATENDER;

    /**
     * Ejecuta la operacion de interpretar.
     * @param valor Valor
     * @return resultado de la operacion
     */
    public static AccionCita interpretar(final String valor) {
        if (valor == null) {
            throw new ReglaNegocioException("Seleccione una accion de agenda.");
        }
        try {
            return valueOf(valor.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ReglaNegocioException("Accion de agenda desconocida.");
        }
    }
}

