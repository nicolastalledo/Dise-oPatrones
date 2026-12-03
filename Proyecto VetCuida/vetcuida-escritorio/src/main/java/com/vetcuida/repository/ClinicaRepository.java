package com.vetcuida.repository;

import com.vetcuida.model.ClinicaVeterinaria;

/**
 * Componente de clinica repository.
 */
public interface ClinicaRepository {

    /**
     * Ejecuta la operacion de obtener.
     * @return resultado de la operacion
     */
    ClinicaVeterinaria obtener();

    /**
     * Persiste .
     * @param clinica Clinica
     */
    void guardar(ClinicaVeterinaria clinica);
}

