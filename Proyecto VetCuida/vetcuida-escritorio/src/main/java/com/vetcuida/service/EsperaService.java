package com.vetcuida.service;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface EsperaService {

    /**
     * Ejecuta la operacion de agregar espera.
     * @param mascota Mascota
     * @param urgente Urgente
     * @param motivo Motivo
     * @return resultado de la operacion
     */
    long agregarEspera(long mascota, boolean urgente, String motivo);

    /**
     * Ejecuta la operacion de cerrar espera.
     * @param id Identificador persistente del registro
     */
    void cerrarEspera(long id);
}

