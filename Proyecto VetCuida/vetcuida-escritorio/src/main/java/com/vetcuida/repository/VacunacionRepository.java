package com.vetcuida.repository;

import com.vetcuida.model.RegistroVacunacion;
import java.util.List;
import java.util.Map;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface VacunacionRepository {

    /**
     * Consulta registro1.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarRegistro1(String tabla, long id);

    /**
     * Consulta mascota2.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarMascota2(Object... parametros);

    /**
     * Consulta vacuna3.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarVacuna3(Object... parametros);

    /**
     * Persiste registro vacunacion4.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarRegistroVacunacion4(RegistroVacunacion registro);
}

