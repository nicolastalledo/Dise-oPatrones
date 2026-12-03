package com.vetcuida.service;

import com.vetcuida.model.AccionCita;
import java.time.LocalDateTime;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface AgendaService {

    /**
     * Ejecuta la operacion de cita.
     * @param mascota Mascota
     * @param veterinario Veterinario
     * @param fecha Fecha
     * @param motivo Motivo
     */
    void cita(long mascota, long veterinario, LocalDateTime fecha, String
            motivo);

    /**
     * Ejecuta la operacion de cambiar cita.
     * @param id Identificador persistente del registro
     * @param accion Accion
     */
    void cambiarCita(long id, AccionCita accion);

    /**
     *  Ejecuta la operacion de cambiar cita.
     *  @param id Identificador persistente del registro
     *  @param accion Accion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    default void cambiarCita(final long id, final String accion) {
        cambiarCita(id, AccionCita.interpretar(accion));
    }

    /**
     * Ejecuta la operacion de reprogramar.
     * @param id Identificador persistente del registro
     * @param fecha Fecha
     */
    void reprogramar(long id, LocalDateTime fecha);

    /**
     * Ejecuta la operacion de atender.
     * @param id Identificador persistente del registro
     * @param diagnostico Diagnostico
     * @param indicaciones Indicaciones
     * @return resultado de la operacion
     */
    long atender(long id, String diagnostico, String indicaciones);
}

