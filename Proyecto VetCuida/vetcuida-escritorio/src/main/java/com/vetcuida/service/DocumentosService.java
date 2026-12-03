package com.vetcuida.service;

/**
 * Componente de documentos service.
 */
public interface DocumentosService {

    /**
     * Ejecuta la operacion de generar.
     * @param mascota Mascota
     * @param constancia Constancia
     * @param html Html
     * @return resultado de la operacion
     */
    String generar(long mascota, boolean constancia, boolean html);
}

