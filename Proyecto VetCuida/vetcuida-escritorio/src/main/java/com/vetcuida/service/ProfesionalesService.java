package com.vetcuida.service;

import java.util.List;
import java.util.Map;

/**
 * Componente de profesionales service.
 */
public interface ProfesionalesService {

    /**
     * Ejecuta la operacion de veterinarios.
     * @return resultado de la operacion
     */
    List<Map<String, Object>> veterinarios();

    /**
     * Ejecuta la operacion de especialidades.
     * @return resultado de la operacion
     */
    List<Map<String, Object>> especialidades();

    /**
     * Ejecuta la operacion de especialidad.
     * @param nombre Nombre utilizado para identificar el registro
     * @param descripcion Descripcion
     * @return resultado de la operacion
     */
    long especialidad(String nombre, String descripcion);

    /**
     * Actualiza .
     * @param veterinario Veterinario
     * @param nombres Nombres
     * @param colegiatura Colegiatura
     * @param especialidad Especialidad
     */
    void actualizar(long veterinario, String nombres, String colegiatura, Long
            especialidad);
}

