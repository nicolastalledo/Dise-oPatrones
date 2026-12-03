package com.vetcuida.pattern.bridge;

/**
 * Componente de representacion.
 */
public interface Representacion {

    /**
     * Ejecuta la operacion de representar.
     * @param titulo Titulo
     * @param contenido Contenedor del modulo seleccionado
     * @return resultado de la operacion
     */
    String representar(String titulo, String contenido);

    /**
     * Ejecuta la operacion de extension.
     * @return resultado de la operacion
     */
    String extension();
}

