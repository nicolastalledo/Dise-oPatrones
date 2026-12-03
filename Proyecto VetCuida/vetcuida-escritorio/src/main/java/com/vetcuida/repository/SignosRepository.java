package com.vetcuida.repository;

import com.vetcuida.model.SignoVital;
import java.util.List;
import java.util.Map;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface SignosRepository {

    /**
     * Consulta registro1.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarRegistro1(String tabla, long id);

    /**
     * Persiste signo vital2.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarSignoVital2(SignoVital registro);
}

