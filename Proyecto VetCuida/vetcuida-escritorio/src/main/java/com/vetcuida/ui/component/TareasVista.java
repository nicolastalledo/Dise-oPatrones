package com.vetcuida.ui.component;

import java.awt.Component;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import javax.swing.SwingWorker;

/**
 * Discards stale results after navigation or logout; never runs JDBC on the
 * EDT.
 */
public final class TareasVista {

    /**
     * Padre.
     */
    private final Component padre;

    /**
     * Version.
     */
    private final LongSupplier version;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorPadre Valor padre
     * @param valorVersion Valor version
     */
    public TareasVista(final Component valorPadre, final LongSupplier
            valorVersion) {
        this.padre = valorPadre;
        this.version = valorVersion;
    }

    /**
     *  Ejecuta la operacion de ejecutar.
     *  @param <T> tipo de resultado de la operacion
     *  @param trabajo Trabajo
     *  @param resultado Resultado
     *  @param fallo Fallo
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public <T> void ejecutar(final Callable<T> trabajo, final Consumer<T>
            resultado, final Runnable fallo) {
        long iniciada = version.getAsLong();
        new SwingWorker<T, Void>() {

            /**
             *  Ejecuta la operacion de do in background.
             *  @return resultado de la operacion
             *  @throws Exception si no puede completarse la operacion
             * @implSpec Las subclases conservan el contrato del caso de uso.
             */
            protected T doInBackground() throws Exception {
                return trabajo.call();
            }

            /**
             *  Ejecuta la operacion de done.
             * @implSpec Las subclases conservan el contrato del caso de uso.
             */
            protected void done() {
                try {
                    T valor = get();
                    if (iniciada == version.getAsLong()) {
                        resultado.accept(valor);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException | RuntimeException e) {
                    if (iniciada == version.getAsLong()) {
                        fallo.run();
                        Formulario.error(padre, e);
                    }
                }
            }
        }.execute();
    }
}

