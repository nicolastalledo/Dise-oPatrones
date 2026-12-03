package com.vetcuida.repository;

import com.vetcuida.model.Especialidad;
import java.util.List;
import java.util.Map;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface ProfesionalesRepository {

    /**
     * Consulta veterinario1.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarVeterinario1(Object... parametros);

    /**
     * Consulta especialidad2.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarEspecialidad2(Object... parametros);

    /**
     * Consulta especialidad3.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarEspecialidad3(Object... parametros);

    /**
     * Persiste especialidad4.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarEspecialidad4(Especialidad registro);

    /**
     * Consulta especialidad5.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarEspecialidad5(Object... parametros);

    /**
     * Consulta veterinario6.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarVeterinario6(Object... parametros);

    /**
     * Actualiza veterinario7.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    int actualizarVeterinario7(Object... parametros);
}

