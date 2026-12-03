package com.vetcuida.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface MembresiasService {

    /**
     * Ejecuta la operacion de membresia.
     * @param propietario Propietario
     * @param plan Plan
     * @param inicio Inicio
     * @param fin Fin
     */
    void membresia(long propietario, long plan, LocalDate inicio, LocalDate
            fin);

    /**
     * Ejecuta la operacion de descuento.
     * @param propietario Propietario
     * @return resultado de la operacion
     */
    BigDecimal descuento(long propietario);
}

