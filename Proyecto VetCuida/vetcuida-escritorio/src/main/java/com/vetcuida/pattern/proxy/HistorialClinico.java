package com.vetcuida.pattern.proxy;

import java.util.List;
import java.util.Map;

/**
 * Componente de historial clinico.
 */
public interface HistorialClinico {

    /**
     * Ejecuta la operacion de consultar.
     * @param mascotaId Mascota id
     * @return resultado de la operacion
     */
    List<Map<String, Object>> consultar(long mascotaId);
}

