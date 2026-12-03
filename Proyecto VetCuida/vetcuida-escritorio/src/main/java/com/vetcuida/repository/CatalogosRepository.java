package com.vetcuida.repository;

import com.vetcuida.model.PlanMembresia;
import com.vetcuida.model.Vacuna;
import java.util.List;
import java.util.Map;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface CatalogosRepository {

    /**
     * Persiste vacuna1.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarVacuna1(Vacuna registro);

    /**
     * Consulta plan membresia2.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarPlanMembresia2(Object... parametros);

    /**
     * Persiste plan membresia3.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarPlanMembresia3(PlanMembresia registro);

    /**
     * Consulta vacuna4.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarVacuna4(Object... parametros);

    /**
     * Consulta plan membresia5.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarPlanMembresia5(Object... parametros);

    /**
     * Actualiza vacuna6.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    int actualizarVacuna6(Object... parametros);

    /**
     * Consulta plan membresia7.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarPlanMembresia7(Object... parametros);

    /**
     * Actualiza plan membresia8.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    int actualizarPlanMembresia8(Object... parametros);
}

