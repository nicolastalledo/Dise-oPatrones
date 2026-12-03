package com.vetcuida.pattern.memento;

import java.util.ArrayDeque;

/**
 * Cuidador: usa una pila LIFO de instantaneas opacas.
 */
public final class HistorialBorrador {

    /**
     * Pila.
     */
    private final ArrayDeque<BorradorConsulta.Instantanea> pila = new
            ArrayDeque<>();

    /**
     *  Persiste .
     *  @param b B
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void guardar(final BorradorConsulta b) {
        pila.push(b.guardar());
    }

    /**
     *  Ejecuta la operacion de restaurar.
     *  @param b B
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public boolean restaurar(final BorradorConsulta b) {
        if (pila.isEmpty()) {
            return false;
        }
        b.restaurar(pila.pop());
        return true;
    }
}

