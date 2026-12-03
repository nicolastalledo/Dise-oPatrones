package com.vetcuida.repository;

import com.vetcuida.model.Mascota;
import com.vetcuida.model.Propietario;
import java.util.List;
import java.util.Optional;

/**
 * Contrato tipado: la persistencia de pacientes no expone SQL al servicio.
 */
public interface PacientesRepository {

    /**
     * Ejecuta la operacion de propietarios.
     * @return resultado de la operacion
     */
    List<Propietario> propietarios();

    /**
     * Ejecuta la operacion de propietario.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    Optional<Propietario> propietario(long id);

    /**
     * Ejecuta la operacion de dni ocupado.
     * @param dni Dni
     * @param excepto Excepto
     * @return resultado de la operacion
     */
    boolean dniOcupado(String dni, Long excepto);

    /**
     * Persiste .
     * @param propietario Propietario
     * @return resultado de la operacion
     */
    long guardar(Propietario propietario);

    /**
     * Ejecuta la operacion de mascotas.
     * @return resultado de la operacion
     */
    List<Mascota> mascotas();

    /**
     * Ejecuta la operacion de mascota.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    Optional<Mascota> mascota(long id);

    /**
     * Persiste .
     * @param mascota Mascota
     * @return resultado de la operacion
     */
    long guardar(Mascota mascota);
}

