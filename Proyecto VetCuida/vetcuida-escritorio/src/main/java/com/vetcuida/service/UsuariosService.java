package com.vetcuida.service;

import com.vetcuida.model.Rol;
import java.util.List;
import java.util.Map;

/**
 * Componente de usuarios service.
 */
public interface UsuariosService {

    /**
     * Ejecuta la operacion de usuarios.
     * @return resultado de la operacion
     */
    List<Map<String, Object>> usuarios();

    /**
     * Ejecuta la operacion de crear usuario.
     * @param nombre Nombre utilizado para identificar el registro
     * @param nombres Nombres
     * @param rol Rol
     * @param clave Clave
     * @return resultado de la operacion
     */
    long crearUsuario(String nombre, String nombres, Rol rol, char[] clave);

    /**
     * Ejecuta la operacion de activar.
     * @param id Identificador persistente del registro
     * @param activo Activo
     */
    void activar(long id, boolean activo);

    /**
     * Ejecuta la operacion de cambiar clave.
     * @param actual Actual
     * @param nueva Nueva
     */
    void cambiarClave(char[] actual, char[] nueva);
}

