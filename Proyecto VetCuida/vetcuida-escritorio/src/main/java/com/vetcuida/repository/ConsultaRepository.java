package com.vetcuida.repository;

import com.vetcuida.model.ConsultaVeterinaria;
import java.util.List;
import java.util.Map;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface ConsultaRepository {

    /**
     * Consulta registro1.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarRegistro1(String tabla, long id);

    /**
     * Persiste consulta veterinaria2.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarConsultaVeterinaria2(ConsultaVeterinaria registro);
}

