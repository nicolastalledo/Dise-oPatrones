package com.vetcuida.repository;

import com.vetcuida.model.CorreccionClinica;
import java.util.List;
import java.util.Map;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface NotasClinicasRepository {

    /**
     * Consulta registro1.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarRegistro1(String tabla, long id);

    /**
     * Persiste correccion clinica2.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarCorreccionClinica2(CorreccionClinica registro);
}

