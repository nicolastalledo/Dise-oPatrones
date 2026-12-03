package com.vetcuida.service;

import com.vetcuida.model.ChipIdentificacion;
import com.vetcuida.model.Mascota;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Identificacion manual opcional. No depende de hardware de lectura.
 */
public interface IdentificacionService {

    /**
     * Ejecuta la operacion de chip.
     * @param mascota Mascota
     * @return resultado de la operacion
     */
    Optional<ChipIdentificacion> chip(long mascota);

    /**
     * Ejecuta la operacion de chips.
     * @return resultado de la operacion
     */
    List<ChipIdentificacion> chips();

    /**
     * Consulta .
     * @param numero Numero
     * @return resultado de la operacion
     */
    Optional<Mascota> buscar(String numero);

    /**
     * Persiste .
     * @param mascota Mascota
     * @param numero Numero
     * @param fecha Fecha
     */
    void guardar(long mascota, String numero, LocalDate fecha);
}

