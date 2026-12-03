package com.vetcuida.exception;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Clasifica restricciones sin exponer detalles JDBC a Swing.
 */
public final class ErroresPersistencia {

    /** Impide crear instancias de este clasificador sin estado. */
    private ErroresPersistencia() {
    }

    /**
     * Traduce una restriccion conocida de la cadena de causas.
     * @param error fallo original de la operacion
     * @return mensaje seguro, o vacio si no reconoce la restriccion
     */
    public static Optional<String> mensaje(final Throwable error) {
        Throwable causa = error;
        while (causa != null) {
            if (causa instanceof SQLException sql) {
                String estado = sql.getSQLState();
                if ("23505".equals(estado)) {
                    return Optional.of("Ya existe un registro con esos "
                            + "datos unicos.");
                }
                if (estado != null && estado.startsWith("23")) {
                    return Optional.of("Revise los datos obligatorios "
                            + "y los registros relacionados.");
                }
            }
            causa = causa.getCause();
        }
        return Optional.empty();
    }
}
