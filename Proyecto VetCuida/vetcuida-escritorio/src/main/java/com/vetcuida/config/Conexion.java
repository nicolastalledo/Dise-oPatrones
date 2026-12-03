package com.vetcuida.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Componente de conexion.
 */
@Component
public final class Conexion {

    /**
     * Url.
     */
    private final String url;

    /**
     * Nombre de la cuenta que realiza la operacion.
     */
    private final String usuario;

    /**
     * Clave.
     */
    private final String clave;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorUrl Valor url
     * @param valorUsuario Valor usuario
     * @param valorClave Valor clave
     */
    public Conexion(@Value("${vetcuida.db.url}") final String valorUrl,
            @Value("${vetcuida.db.user}") final String valorUsuario,
            @Value("${vetcuida.db.password}") final String valorClave) {
        this.url = valorUrl;
        this.usuario = valorUsuario;
        this.clave = valorClave;
    }

    /**
     *  Ejecuta la operacion de abrir.
     *  @return resultado de la operacion
     *  @throws SQLException si no puede completarse la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Connection abrir() throws SQLException {
        return DriverManager.getConnection(url, usuario, clave);
    }
}

