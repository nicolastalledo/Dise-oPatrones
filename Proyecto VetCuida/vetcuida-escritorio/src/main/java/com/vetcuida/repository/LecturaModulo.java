package com.vetcuida.repository;

import com.vetcuida.model.Rol;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Componente de lectura modulo.
 */
public interface LecturaModulo {

    /**
     * Ejecuta la operacion de nombre.
     * @return resultado de la operacion
     */
    String nombre();

    /**
     * Ejecuta la operacion de roles.
     * @return resultado de la operacion
     */
    Set<Rol> roles();

    /**
     * Ejecuta la operacion de leer.
     * @return resultado de la operacion
     */
    List<Map<String, Object>> leer();
}

