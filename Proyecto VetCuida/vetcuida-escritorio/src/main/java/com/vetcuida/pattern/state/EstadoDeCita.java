package com.vetcuida.pattern.state;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.EstadoCita;

/**
 * Componente de estado de cita.
 */
public interface EstadoDeCita {

    /**
     *  Ejecuta la operacion de confirmar.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    default EstadoCita confirmar() {
        throw new ReglaNegocioException("Esta cita no se puede confirmar.");
    }

    /**
     *  Ejecuta la operacion de cancelar.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    default EstadoCita cancelar() {
        throw new ReglaNegocioException("Esta cita no se puede cancelar.");
    }

    /**
     *  Ejecuta la operacion de atender.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    default EstadoCita atender() {
        throw new ReglaNegocioException("Primero confirme la cita.");
    }

    /**
     * Ejecuta la operacion de de.
     * @param estado Estado
     * @return resultado de la operacion
     */
    static EstadoDeCita de(final EstadoCita estado) {
        return switch (estado) {
            case PROGRAMADA ->
                new Programada();
            case CONFIRMADA ->
                new Confirmada();
            case ATENDIDA ->
                new Atendida();
            case CANCELADA ->
                new Cancelada();
        };
    }

    /**
     * Componente de programada.
     */
    final class Programada implements EstadoDeCita {

        /**
         *  Ejecuta la operacion de confirmar.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public EstadoCita confirmar() {
            return EstadoCita.CONFIRMADA;
        }

        /**
         *  Ejecuta la operacion de cancelar.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public EstadoCita cancelar() {
            return EstadoCita.CANCELADA;
        }
    }

    /**
     * Componente de confirmada.
     */
    final class Confirmada implements EstadoDeCita {

        /**
         *  Ejecuta la operacion de cancelar.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public EstadoCita cancelar() {
            return EstadoCita.CANCELADA;
        }

        /**
         *  Ejecuta la operacion de atender.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public EstadoCita atender() {
            return EstadoCita.ATENDIDA;
        }
    }

    /**
     * Componente de atendida.
     */
    final class Atendida implements EstadoDeCita {
    }

    /**
     * Componente de cancelada.
     */
    final class Cancelada implements EstadoDeCita {
    }
}

