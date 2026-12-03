package com.vetcuida.repository;

import java.util.List;
import java.util.Map;

/**
 * Contrato JDBC de infraestructura. Los servicios conservan las reglas de
 * negocio.
 */
public interface DatosRepository {

    /**
     *  Componente de trabajo.
     * @param <T> tipo del resultado transaccional
     */
    @FunctionalInterface
    interface Trabajo<T> {

        /**
         * Ejecuta la operacion de ejecutar.
         * @param datos Acceso JDBC compartido y contexto transaccional
         * @return resultado de la operacion
         */
        T ejecutar(DatosRepository datos);
    }

    /**
     * Ejecuta la operacion de en transaccion.
     * @param <T> tipo de resultado de la operacion
     * @param trabajo Trabajo
     * @return resultado de la operacion
     */
    <T> T enTransaccion(Trabajo<T> trabajo);

    /**
     * Ejecuta la operacion de consultar.
     * @param sql Sql
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> consultar(String sql, Object... parametros);

    /**
     * Ejecuta la operacion de insertar.
     * @param sql Sql
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    long insertar(String sql, Object... parametros);

    /**
     * Ejecuta la operacion de ejecutar.
     * @param sql Sql
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    int ejecutar(String sql, Object... parametros);
}

