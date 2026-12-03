package com.vetcuida.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad de dominio. Lombok genera acceso a campos y constructor vacio.
 */
@Getter
@Setter
@NoArgsConstructor
public final class Usuario {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Nombre utilizado para identificar el registro.
     */
    private String nombre;

    /**
     * Resumen PBKDF2; nunca almacena la clave en claro.
     */
    private String claveHash;

    /**
     * Rol.
     */
    private Rol rol;

    /**
     * Activo.
     */
    private boolean activo;

    /**
     * Cambio clave.
     */
    private boolean cambioClave;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorNombre Valor nombre
     * @param valorClaveHash Valor clave hash
     * @param valorRol Valor rol
     * @param valorActivo Valor activo
     * @return resultado de la operacion
     */
    public static Usuario paraRegistro1(final String valorNombre, final String
            valorClaveHash, final Rol valorRol, final boolean valorActivo) {
        var r = new Usuario();
        r.setNombre(valorNombre);
        r.setClaveHash(valorClaveHash);
        r.setRol(valorRol);
        r.setActivo(valorActivo);
        return r;
    }
}

