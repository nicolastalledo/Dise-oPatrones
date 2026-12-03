package com.vetcuida.repository;

import com.vetcuida.model.ChipIdentificacion;
import java.util.List;
import java.util.Optional;

/**
 * Componente de identificacion repository.
 */
public interface IdentificacionRepository {

    /**
     * Ejecuta la operacion de de mascota.
     * @param mascota Mascota
     * @return resultado de la operacion
     */
    Optional<ChipIdentificacion> deMascota(long mascota);

    /**
     * Ejecuta la operacion de mascota de numero.
     * @param numero Numero
     * @return resultado de la operacion
     */
    Optional<Long> mascotaDeNumero(String numero);

    /**
     * Ejecuta la operacion de listar.
     * @return resultado de la operacion
     */
    List<ChipIdentificacion> listar();

    /**
     * Persiste .
     * @param chip Chip
     */
    void guardar(ChipIdentificacion chip);
}

