package com.vetcuida.model;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad de dominio. Lombok genera acceso a campos y constructor vacio.
 */
@Getter
@Setter
@NoArgsConstructor
public final class Cita {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Mascota id.
     */
    private Long mascotaId;

    /**
     * Veterinario id.
     */
    private Long veterinarioId;

    /**
     * Fecha.
     */
    private LocalDateTime fecha;

    /**
     * Motivo.
     */
    private String motivo;

    /**
     * Estado.
     */
    private EstadoCita estado;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorMascotaId Valor mascota id
     * @param valorVeterinarioId Valor veterinario id
     * @param valorFecha Valor fecha
     * @param valorMotivo Valor motivo
     * @return resultado de la operacion
     */
    public static Cita paraRegistro1(final Long valorMascotaId, final Long
            valorVeterinarioId, final LocalDateTime valorFecha, final String
            valorMotivo) {
        var r = new Cita();
        r.setMascotaId(valorMascotaId);
        r.setVeterinarioId(valorVeterinarioId);
        r.setFecha(valorFecha);
        r.setMotivo(valorMotivo);
        return r;
    }
}

