package com.vetcuida.repository;

import com.vetcuida.model.SolicitudEspera;
import java.util.List;
import java.util.Map;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface EsperaRepository {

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
     * Consulta solicitud espera3.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarSolicitudEspera3(Object... parametros);

    /**
     * Persiste solicitud espera4.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarSolicitudEspera4(SolicitudEspera registro);

    /**
     * Actualiza solicitud espera5.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    int actualizarSolicitudEspera5(Object... parametros);
}

