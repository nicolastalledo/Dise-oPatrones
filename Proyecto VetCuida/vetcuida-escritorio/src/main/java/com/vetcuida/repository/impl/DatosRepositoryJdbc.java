package com.vetcuida.repository.impl;

import com.vetcuida.config.Conexion;
import com.vetcuida.repository.DatosRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de datos repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class DatosRepositoryJdbc implements DatosRepository {

    /**
     * Conexion.
     */
    private final Conexion conexion;

    /**
     * Actual.
     */
    private final ThreadLocal<Connection> actual = new ThreadLocal<>();

    /**
     *  Componente de sql.
     * @param <T> tipo del resultado transaccional
     */
    @FunctionalInterface
    private interface Sql<T> {

        /**
         * Ejecuta la operacion de ejecutar.
         * @param c C
         * @return resultado de la operacion
         * @throws SQLException si no puede completarse la operacion
         */
        T ejecutar(Connection c) throws SQLException;
    }

    /**
     * Ejecuta la operacion de usar.
     * @param <T> tipo de resultado de la operacion
     * @param operacion Operacion
     * @return resultado de la operacion
     */
    private <T> T usar(final Sql<T> operacion) {
        try {
            if (actual.get() != null) {
                return operacion.ejecutar(actual.get());
            }
            try (Connection c = conexion.abrir()) {
                return operacion.ejecutar(c);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo completar la "
                    + "operacion de " + "datos. Revise duplicados y "
                    + "referencias.", e);
        }
    }

    /**
     *  Ejecuta la operacion de en transaccion.
     *  @param <T> tipo de resultado de la operacion
     *  @param trabajo Trabajo
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public <T> T enTransaccion(final Trabajo<T> trabajo) {
        if (actual.get() != null) {
            return trabajo.ejecutar(this);
        }
        try (Connection c = conexion.abrir()) {
            c.setAutoCommit(false);
            actual.set(c);
            try {
                T r = trabajo.ejecutar(this);
                c.commit();
                return r;
            } catch (RuntimeException | Error e) {
                try {
                    c.rollback();
                } catch (SQLException rollback) {
                    e.addSuppressed(rollback);
                }
                throw e;
            } finally {
                actual.remove();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo confirmar la "
                    + "transaccion.", e);
        }
    }

    /**
     * Ejecuta la operacion de parametros.
     * @param p P
     * @param args Args
     * @throws SQLException si no puede completarse la operacion
     */
    private void parametros(final PreparedStatement p, final Object[] args)
            throws SQLException {
        for (int i = 0; i < args.length; i++) {
            p.setObject(i + 1, args[i]);
        }
    }

    /**
     *  Ejecuta la operacion de consultar.
     *  @param sql Sql
     *  @param args Args
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> consultar(final String sql, final
            Object... args) {
        return usar(c -> {
            try (PreparedStatement p = c.prepareStatement(sql)) {
                parametros(p, args);
                try (ResultSet r = p.executeQuery()) {
                    List<Map<String, Object>> filas = new ArrayList<>();
                    while (r.next()) {
                        Map<String, Object> f = new LinkedHashMap<>();
                        for (int i = 1; i <= r.getMetaData().getColumnCount();
                                i++) {
                            f.put(r.getMetaData().getColumnLabel(i)
                                    .toLowerCase(Locale.ROOT), r.getObject(i));
                        }
                        filas.add(f);
                    }
                    return filas;
                }
            }
        });
    }

    /**
     *  Ejecuta la operacion de insertar.
     *  @param sql Sql
     *  @param args Args
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long insertar(final String sql, final Object... args) {
        return usar(c -> {
            try (PreparedStatement p = c.prepareStatement(sql, Statement
                    .RETURN_GENERATED_KEYS)) {
                parametros(p, args);
                p.executeUpdate();
                try (ResultSet r = p.getGeneratedKeys()) {
                    if (r.next()) {
                        return r.getLong(1);
                    }
                    throw new SQLException("Sin identificador generado");
                }
            }
        });
    }

    /**
     *  Ejecuta la operacion de ejecutar.
     *  @param sql Sql
     *  @param args Args
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int ejecutar(final String sql, final Object... args) {
        return usar(c -> {
            try (PreparedStatement p = c.prepareStatement(sql)) {
                parametros(p, args);
                return p.executeUpdate();
            }
        });
    }
}

