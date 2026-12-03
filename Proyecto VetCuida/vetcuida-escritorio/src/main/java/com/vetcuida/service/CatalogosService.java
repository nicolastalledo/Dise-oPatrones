package com.vetcuida.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Componente de catalogos service.
 */
public interface CatalogosService {

    /**
     * Ejecuta la operacion de catalogo.
     * @param tipo Tipo
     * @return resultado de la operacion
     */
    List<Map<String, Object>> catalogo(String tipo);

    /**
     * Ejecuta la operacion de vacuna.
     * @param nombre Nombre utilizado para identificar el registro
     * @param especie Especie
     * @return resultado de la operacion
     */
    long vacuna(String nombre, String especie);

    /**
     * Ejecuta la operacion de plan.
     * @param nombre Nombre utilizado para identificar el registro
     * @param descuento Descuento
     * @param prioridad Prioridad
     * @return resultado de la operacion
     */
    long plan(String nombre, BigDecimal descuento, int prioridad);

    /**
     * Ejecuta la operacion de editar vacuna.
     * @param id Identificador persistente del registro
     * @param nombre Nombre utilizado para identificar el registro
     * @param especie Especie
     */
    void editarVacuna(long id, String nombre, String especie);

    /**
     * Ejecuta la operacion de editar plan.
     * @param id Identificador persistente del registro
     * @param nombre Nombre utilizado para identificar el registro
     * @param descuento Descuento
     * @param prioridad Prioridad
     */
    void editarPlan(long id, String nombre, BigDecimal descuento, int
            prioridad);
}

