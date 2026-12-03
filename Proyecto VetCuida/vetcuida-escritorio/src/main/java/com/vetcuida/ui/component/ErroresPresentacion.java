package com.vetcuida.ui.component;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.exception.ErroresPersistencia;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ExecutionException;
import org.slf4j.LoggerFactory;

/**
 * Translates expected failures, logs technical details without exposing them
 * in dialogs.
 */
public final class ErroresPresentacion {

    /**
     * Inicializa las dependencias y el estado del componente.
     */
    private ErroresPresentacion() {
    }

    /**
     * Ejecuta la operacion de mensaje.
     * @param errorEntrada Error recibido de la operacion
     * @return resultado de la operacion
     */
    public static String mensaje(final Throwable errorEntrada) {
        Throwable error = errorEntrada;
        while (error instanceof ExecutionException && error.getCause()
                != null) {
            error = error.getCause();
        }
        if (error instanceof ReglaNegocioException) {
            return error.getMessage();
        }
        if (error instanceof DateTimeParseException) {
            return "Fecha invalida. Use " + "AAAA-MM-DD; para citas agregue "
                    + "HH:mm.";
        }
        if (error instanceof NumberFormatException) {
            return "Revise los valores numericos " + "ingresados.";
        }
        var restriccion = ErroresPersistencia.mensaje(error);
        if (restriccion.isPresent()) {
            return restriccion.get();
        }
        LoggerFactory.getLogger(ErroresPresentacion.class)
                .error("No se pudo completar la operacion", error);
        return "No se pudo completar la operacion. "
                + "Revise el registro de errores.";
    }
}

