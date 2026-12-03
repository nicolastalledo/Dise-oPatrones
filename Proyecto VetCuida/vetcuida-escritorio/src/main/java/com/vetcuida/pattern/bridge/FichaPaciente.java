package com.vetcuida.pattern.bridge;

/**
 * Componente de ficha paciente.
 */
public final class FichaPaciente extends Documento {

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param r R
     */
    public FichaPaciente(final Representacion r) {
        super(r);
    }

    /**
     *  Ejecuta la operacion de titulo.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    protected String titulo() {
        return "VetCuida - Ficha del paciente";
    }
}

