package com.vetcuida.repository;

import com.vetcuida.model.Diagnostico;
import com.vetcuida.model.Recordatorio;
import java.util.List;

/**
 * Componente de seguimiento repository.
 */
public interface SeguimientoRepository {

    /**
     * Persiste .
     * @param diagnostico Diagnostico
     * @return resultado de la operacion
     */
    long guardar(Diagnostico diagnostico);

    /**
     * Persiste .
     * @param recordatorio Recordatorio
     * @return resultado de la operacion
     */
    long guardar(Recordatorio recordatorio);

    /**
     * Ejecuta la operacion de diagnosticos.
     * @return resultado de la operacion
     */
    List<Diagnostico> diagnosticos();

    /**
     * Ejecuta la operacion de recordatorios.
     * @return resultado de la operacion
     */
    List<Recordatorio> recordatorios();

    /**
     * Ejecuta la operacion de consulta existe.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    boolean consultaExiste(long id);

    /**
     * Ejecuta la operacion de mascota existe.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    boolean mascotaExiste(long id);

    /**
     * Ejecuta la operacion de atender.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    int atender(long id);
}

