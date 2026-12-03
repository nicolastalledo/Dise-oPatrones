package com.vetcuida.service;

import com.vetcuida.dto.Cotizacion;
import java.util.List;
import java.util.Map;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface PresupuestosService {

    /**
     * Ejecuta la operacion de cotizar.
     * @param mascota Mascota
     * @param analisis Analisis
     * @param curacion Curacion
     * @return resultado de la operacion
     */
    Cotizacion cotizar(long mascota, boolean analisis, boolean curacion);

    /**
     * Persiste presupuesto.
     * @param mascota Mascota
     * @param analisis Analisis
     * @param curacion Curacion
     * @return resultado de la operacion
     */
    long guardarPresupuesto(long mascota, boolean analisis, boolean curacion);

    /**
     * Ejecuta la operacion de anular presupuesto.
     * @param id Identificador persistente del registro
     * @param motivo Motivo
     */
    void anularPresupuesto(long id, String motivo);

    /**
     * Ejecuta la operacion de detalle presupuesto.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> detallePresupuesto(long id);
}

