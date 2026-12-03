package com.vetcuida.service;

import com.vetcuida.model.Mascota;
import com.vetcuida.model.Propietario;
import java.util.List;

/**
 * Componente de pacientes service.
 */
public interface PacientesService {

    /**
     * Ejecuta la operacion de propietarios.
     * @return resultado de la operacion
     */
    List<Propietario> propietarios();

    /**
     * Ejecuta la operacion de mascotas.
     * @return resultado de la operacion
     */
    List<Mascota> mascotas();

    /**
     * Ejecuta la operacion de propietario.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    Propietario propietario(long id);

    /**
     * Ejecuta la operacion de mascota.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    Mascota mascota(long id);

    /**
     * Persiste .
     * @param propietario Propietario
     * @return resultado de la operacion
     */
    long guardar(Propietario propietario);

    /**
     * Persiste .
     * @param mascota Mascota
     * @return resultado de la operacion
     */
    long guardar(Mascota mascota);
}

