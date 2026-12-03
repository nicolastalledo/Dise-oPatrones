package com.vetcuida.service;

import com.vetcuida.dto.LineaReceta;
import java.util.List;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface RecetasService {

    /**
     * Ejecuta la operacion de medicamento.
     * @param nombre Nombre utilizado para identificar el registro
     * @param presentacion Presentacion
     * @param concentracion Concentracion
     * @return resultado de la operacion
     */
    long medicamento(String nombre, String presentacion, String concentracion);

    /**
     * Ejecuta la operacion de receta.
     * @param consulta Consulta
     * @param observaciones Observaciones
     * @param lineas Lineas
     * @return resultado de la operacion
     */
    long receta(long consulta, String observaciones, List<LineaReceta> lineas);
}

