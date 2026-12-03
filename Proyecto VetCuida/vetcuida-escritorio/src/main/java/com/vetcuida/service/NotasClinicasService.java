package com.vetcuida.service;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface NotasClinicasService {

    /**
     * Ejecuta la operacion de corregir.
     * @param consulta Consulta
     * @param motivo Motivo
     * @param nota Nota
     * @return resultado de la operacion
     */
    long corregir(long consulta, String motivo, String nota);
}

