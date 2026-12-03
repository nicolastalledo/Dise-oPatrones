package com.vetcuida.validation;

import com.vetcuida.exception.ReglaNegocioException;

/**
 * Validaciones sintacticas compartidas; no contiene consultas ni permisos.
 */
public final class Validaciones {

    /**
     * Valor de limite clave 128.
     */
    private static final int LIMITE_CLAVE_128 = 128;

    /**
     * Valor de limite clave 8.
     */
    private static final int LIMITE_CLAVE_8 = 8;

    /**
     * Inicializa las dependencias y el estado del componente.
     */
    private Validaciones() {
    }

    /**
     * Ejecuta la operacion de texto.
     * @param valor Valor
     * @param campo Campo
     * @param maximo Maximo
     * @param obligatorio Obligatorio
     * @return resultado de la operacion
     */
    public static String texto(final String valor, final String campo, final
            int maximo, final boolean obligatorio) {
        String limpio = valor == null ? "" : valor.strip();
        if ((obligatorio && limpio.isEmpty()) || limpio.length() > maximo) {
            throw new ReglaNegocioException(campo + ": revise el valor (max. "
                    + maximo + ").");
        }
        return limpio;
    }

    /**
     * Ejecuta la operacion de requerido.
     * @param valor Valor
     * @param campo Campo
     * @param maximo Maximo
     * @return resultado de la operacion
     */
    public static String requerido(final String valor, final String campo,
            final int maximo) {
        return texto(valor, campo, maximo, true);
    }

    /**
     * Comprueba la estructura basica de un correo sin expresiones regulares.
     * No comprueba que el buzon exista ni que pueda recibir mensajes.
     * @param correo direccion que se desea validar
     * @return verdadero si tiene usuario, dominio y separadores validos
     */
    public static boolean correoValido(final String correo) {
        if (correo == null || correo.isEmpty()) {
            return false;
        }
        int arroba = correo.indexOf('@');
        int punto = correo.lastIndexOf('.');
        if (arroba <= 0 || arroba != correo.lastIndexOf('@')
                || punto <= arroba + 1 || punto == correo.length() - 1) {
            return false;
        }
        for (int i = 0; i < correo.length(); i++) {
            if (Character.isWhitespace(correo.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Ejecuta la operacion de clave.
     * @param valor Valor
     */
    public static void clave(final char[] valor) {
        if (valor == null || valor.length < LIMITE_CLAVE_8 || valor.length
                > LIMITE_CLAVE_128) {
            throw new ReglaNegocioException("La clave debe tener entre 8 y "
                    + "128 caracteres.");
        }
    }
}

