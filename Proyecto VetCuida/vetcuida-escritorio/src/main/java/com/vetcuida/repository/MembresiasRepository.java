package com.vetcuida.repository;

import com.vetcuida.model.HistorialMembresia;
import com.vetcuida.model.Membresia;
import java.util.List;
import java.util.Map;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface MembresiasRepository {

    /**
     * Consulta registro1.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarRegistro1(String tabla, long id);

    /**
     * Actualiza membresia2.
     * @param registro Registro
     * @return resultado de la operacion
     */
    int actualizarMembresia2(Membresia registro);

    /**
     * Persiste historial membresia3.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarHistorialMembresia3(HistorialMembresia registro);

    /**
     * Consulta membresia4.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarMembresia4(Object... parametros);
}

