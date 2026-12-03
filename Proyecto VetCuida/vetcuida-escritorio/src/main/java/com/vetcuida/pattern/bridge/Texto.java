package com.vetcuida.pattern.bridge;

/**
 * Componente de texto.
 */
public final class Texto implements Representacion {

    /**
     *  Ejecuta la operacion de representar.
     *  @param titulo Titulo
     *  @param contenido Contenedor del modulo seleccionado
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String representar(final String titulo, final String contenido) {
        return titulo + System.lineSeparator() + contenido;
    }

    /**
     *  Ejecuta la operacion de extension.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String extension() {
        return ".txt";
    }
}

