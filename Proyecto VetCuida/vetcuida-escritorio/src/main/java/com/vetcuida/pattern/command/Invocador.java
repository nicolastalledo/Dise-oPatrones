package com.vetcuida.pattern.command;

/**
 * Componente de invocador.
 */
public final class Invocador {

    /**
     *  Ejecuta la operacion de ejecutar.
     *  @param comando Comando
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void ejecutar(final Comando comando) {
        comando.ejecutar();
    }
}

