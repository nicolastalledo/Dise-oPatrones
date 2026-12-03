package com.vetcuida.config;

import com.vetcuida.repository.DatosRepository;
import java.nio.charset.StandardCharsets;

/**
 * Componente de migraciones.
 */
public final class Migraciones {

    /**
     * Valor de limite aplicar 5.
     */
    private static final int LIMITE_APLICAR_5 = 5;

    /**
     * Valor de limite aplicar 4.
     */
    private static final int LIMITE_APLICAR_4 = 4;

    /**
     * Valor de limite aplicar 3.
     */
    private static final int LIMITE_APLICAR_3 = 3;

    /**
     * Inicializa las dependencias y el estado del componente.
     */
    private Migraciones() {
    }

    /**
     * Ejecuta la operacion de aplicar.
     * @param datos Acceso JDBC compartido y contexto transaccional
     * @throws Exception si no puede completarse la operacion
     */
    public static void aplicar(final DatosRepository datos) throws Exception {
        datos.ejecutar("CREATE TABLE IF NOT EXISTS "
                + "schema_version(version INTEGER " + "PRIMARY "
                + "KEY, aplicada TIMESTAMP NOT NULL)");
        aplicar(datos, LIMITE_APLICAR_3, "V003__pacientes_y_operaciones.sql");
        aplicar(datos, LIMITE_APLICAR_4, "V004__clinica_y_especie.sql");
        aplicar(datos, LIMITE_APLICAR_5, "V005__cambio_clave.sql");
    }

    /**
     * Ejecuta la operacion de aplicar.
     * @param datos Acceso JDBC compartido y contexto transaccional
     * @param version Version
     * @param archivo Archivo
     * @throws Exception si no puede completarse la operacion
     */
    private static void aplicar(final DatosRepository datos, final int
            version, final String archivo) throws Exception {
        if (!datos.consultar("SELECT version FROM " + "schema_version WHERE "
                + "version=?", version).isEmpty()) {
            return;
        }
        try (var in = Migraciones.class.getResourceAsStream("/db/migration/"
                + archivo)) {
            if (in == null) {
                throw new IllegalStateException("No se encontro la migracion "
                        + version);
            }
            for (String sql : new String(in.readAllBytes(), StandardCharsets
                    .UTF_8).split(";")) {
                if (!sql.isBlank()) {
                    datos.ejecutar(sql);
                }
            }
        }
        datos.ejecutar("INSERT INTO " + "schema_version(version,aplicada) "
                + "VALUES(?,CURRENT_TIMESTAMP)", version);
    }
}

