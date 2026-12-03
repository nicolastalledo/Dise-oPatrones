package com.vetcuida.service;

import java.time.LocalDate;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface VacunacionService {

    /**
     * Ejecuta la operacion de vacunacion.
     * @param mascota Mascota
     * @param vacuna Vacuna
     * @param veterinario Veterinario
     * @param fecha Fecha
     * @param proxima Proxima
     * @param lote Lote
     */
    void vacunacion(long mascota, long vacuna, long veterinario, LocalDate
            fecha, LocalDate proxima, String lote);
}

