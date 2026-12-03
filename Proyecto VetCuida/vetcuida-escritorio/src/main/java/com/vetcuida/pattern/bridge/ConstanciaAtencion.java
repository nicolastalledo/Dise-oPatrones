package com.vetcuida.pattern.bridge;

/**
 * Componente de constancia atencion.
 */
public final class ConstanciaAtencion extends Documento {

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param r R
     */
    public ConstanciaAtencion(final Representacion r) {
        super(r);
    }

    /**
     *  Ejecuta la operacion de titulo.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    protected String titulo() {
        return "VetCuida - Constancia de atencion";
    }
}

