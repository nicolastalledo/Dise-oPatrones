package com.vetcuida.service;

import com.vetcuida.exception.ReglaNegocioException;
import java.time.LocalDate;
import java.time.Period;

/**
 * Edad cronologica; no impone etapas clinicas universales por especie o raza.
 */
public final class EdadMascota {

    /**
     * Inicializa las dependencias y el estado del componente.
     */
    private EdadMascota() {
    }

    /**
     * Ejecuta la operacion de describir.
     * @param nacimiento Nacimiento
     * @param estimado Estimado
     * @param hoy Hoy
     * @return resultado de la operacion
     */
    public static String describir(final LocalDate nacimiento, final boolean
            estimado, final LocalDate hoy) {
        if (nacimiento == null) {
            return "No registrada";
        }
        if (nacimiento.isAfter(hoy)) {
            throw new
                    ReglaNegocioException("El nacimiento no puede ser futuro.");
        }
        Period p = Period.between(nacimiento, hoy);
        String edad = p.getYears() > 0 ? p.getYears() + " a, " + p.getMonths()
                + " m" : p.getMonths() > 0 ? p.getMonths() + " m, " + p
                .getDays() + " d" : p.getDays() + " dias";
        return (estimado ? "Aprox. " : "") + edad;
    }
}

