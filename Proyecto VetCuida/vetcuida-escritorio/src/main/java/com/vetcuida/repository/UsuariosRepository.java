package com.vetcuida.repository;

import com.vetcuida.model.Usuario;
import com.vetcuida.model.Veterinario;
import java.util.List;
import java.util.Map;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface UsuariosRepository {

    /**
     * Consulta usuario1.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarUsuario1(Object... parametros);

    /**
     * Consulta usuario2.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarUsuario2(Object... parametros);

    /**
     * Persiste usuario3.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarUsuario3(Usuario registro);

    /**
     * Persiste veterinario4.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarVeterinario4(Veterinario registro);

    /**
     * Consulta usuario5.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarUsuario5(Object... parametros);

    /**
     * Actualiza usuario6.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    int actualizarUsuario6(Object... parametros);

    /**
     * Consulta usuario7.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarUsuario7(Object... parametros);

    /**
     * Actualiza usuario8.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    int actualizarUsuario8(Object... parametros);
}

