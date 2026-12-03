package com.vetcuida.pattern.observer;

import java.util.concurrent.CopyOnWriteArrayList;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Componente de eventos clinica.
 */
@Component
public final class EventosClinica implements PublicadorEventos {

    /**
     * Componente de observador.
     */
    public interface Observador {

        /**
         * Actualiza .
         */
        void actualizar();
    }

    /**
     * Observadores.
     */
    private final CopyOnWriteArrayList<Observador> observadores = new
            CopyOnWriteArrayList<>();

    /**
     *  Ejecuta la operacion de suscribir.
     *  @param o O
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public AutoCloseable suscribir(final Observador o) {
        observadores.add(o);
        return () -> observadores.remove(o);
    }

    /**
     *  Ejecuta la operacion de publicar.
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void publicar() {
        for (Observador o : observadores) {
            try {
                o.actualizar();
            } catch (RuntimeException e) {
                LoggerFactory.getLogger(getClass())
                        .warn("No se pudo actualizar una vista", e);
            }
        }
    }
}

