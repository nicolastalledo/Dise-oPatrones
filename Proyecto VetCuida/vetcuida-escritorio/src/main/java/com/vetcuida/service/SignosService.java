package com.vetcuida.service;

import java.math.BigDecimal;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface SignosService {

    /**
     * Ejecuta la operacion de signos.
     * @param consulta Consulta
     * @param peso Peso
     * @param temperatura Temperatura
     * @param pulso Pulso
     * @return resultado de la operacion
     */
    long signos(long consulta, BigDecimal peso, BigDecimal temperatura,
            Integer pulso);
}

