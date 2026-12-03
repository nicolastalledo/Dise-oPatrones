package com.vetcuida.service;

import com.vetcuida.model.ClinicaVeterinaria;

/**
 * Componente de clinica configuracion service.
 */
public interface ClinicaConfiguracionService {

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

