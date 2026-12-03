package com.vetcuida.repository;

import com.vetcuida.model.Usuario;
import java.util.Optional;

/**
 * Authentication needs only an active account, not a generic query engine.
 */
public interface AutenticacionRepository {

    /**
     * Consulta activo.
     * @param nombre Nombre utilizado para identificar el registro
     * @return resultado de la operacion
     */
    Optional<Usuario> buscarActivo(String nombre);
}

