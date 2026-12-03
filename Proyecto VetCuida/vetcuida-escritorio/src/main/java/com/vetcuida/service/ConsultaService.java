package com.vetcuida.service;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface ConsultaService {

    /**
     * Ejecuta la operacion de consulta.
     * @param mascota Mascota
     * @param veterinario Veterinario
     * @param motivo Motivo
     * @param diagnostico Diagnostico
     * @param indicaciones Indicaciones
     */
    void consulta(long mascota, long veterinario, String motivo, String
            diagnostico, String indicaciones);
}

