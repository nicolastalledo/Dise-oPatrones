package com.vetcuida.repository;

import java.util.List;
import java.util.Map;

/**
 * Componente de catalogo lecturas.
 */
public interface CatalogoLecturas {

    /**
     * Ejecuta la operacion de modulos.
     * @return resultado de la operacion
     */
    List<LecturaModulo> modulos();

    /**
     * Ejecuta la operacion de resumen.
     * @return resultado de la operacion
     */
    Map<String, Object> resumen();
}

