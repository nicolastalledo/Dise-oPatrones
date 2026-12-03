package com.vetcuida.service;

import java.util.List;
import java.util.Map;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface ConsultaDatos {

    /**
     * Ejecuta la operacion de resumen.
     * @return resultado de la operacion
     */
    Map<String, Object> resumen();

    /**
     * Ejecuta la operacion de listar.
     * @param modulo Modulo
     * @return resultado de la operacion
     */
    List<Map<String, Object>> listar(String modulo);
}

