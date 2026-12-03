package com.vetcuida.service;

import com.vetcuida.model.Diagnostico;
import com.vetcuida.model.Recordatorio;
import java.time.LocalDate;
import java.util.List;

/**
 * Componente de seguimiento paciente service.
 */
public interface SeguimientoPacienteService {

    /**
     * Ejecuta la operacion de diagnostico.
     * @param consulta Consulta
     * @param descripcion Descripcion
     * @param codigo Codigo
     * @return resultado de la operacion
     */
    long diagnostico(long consulta, String descripcion, String codigo);

    /**
     * Ejecuta la operacion de recordatorio.
     * @param mascota Mascota
     * @param descripcion Descripcion
     * @param fecha Fecha
     * @return resultado de la operacion
     */
    long recordatorio(long mascota, String descripcion, LocalDate fecha);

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
     * Ejecuta la operacion de atender.
     * @param id Identificador persistente del registro
     */
    void atender(long id);
}

