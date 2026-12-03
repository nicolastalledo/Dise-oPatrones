package com.vetcuida.service;

import java.time.LocalDate;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface TratamientosService {

    /**
     * Ejecuta la operacion de tratamiento.
     * @param consulta Consulta
     * @param descripcion Descripcion
     * @param inicio Inicio
     * @param fin Fin
     * @return resultado de la operacion
     */
    long tratamiento(long consulta, String descripcion, LocalDate inicio,
            LocalDate fin);
}

