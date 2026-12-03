package com.vetcuida.pattern.bridge;

/**
 * Componente de documento.
 */
public abstract class Documento {

    /**
     * Representacion.
     */
    private final Representacion representacion;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param r R
     */
    protected Documento(final Representacion r) {
        representacion = r;
    }

    /**
     * Ejecuta la operacion de titulo.
     * @return resultado de la operacion
     */
    protected abstract String titulo();

    /**
     *  Ejecuta la operacion de generar.
     *  @param contenido Contenedor del modulo seleccionado
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String generar(final String contenido) {
        return representacion.representar(titulo(), contenido);
    }

    /**
     *  Ejecuta la operacion de extension.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String extension() {
        return representacion.extension();
    }
}

