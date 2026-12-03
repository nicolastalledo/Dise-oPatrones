package com.vetcuida.pattern.memento;

import java.util.Objects;

/**
 * Originador: la instantanea incluye solo texto de un borrador, nunca datos
 * confirmados.
 */
public final class BorradorConsulta {

    /**
     * Texto.
     */
    private String texto = "";

    /**
     *  Ejecuta la operacion de editar.
     *  @param valorTexto Valor texto
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void editar(final String valorTexto) {
        this.texto = Objects.requireNonNull(valorTexto);
    }

    /**
     *  Ejecuta la operacion de texto.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String texto() {
        return texto;
    }

    /**
     *  Persiste .
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Instantanea guardar() {
        return new Instantanea(texto);
    }

    /**
     *  Ejecuta la operacion de restaurar.
     *  @param i I
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void restaurar(final Instantanea i) {
        texto = i.texto;
    }

    /**
     * Componente de instantanea.
     */
    public static final class Instantanea {

        /**
         * Texto.
         */
        private final String texto;

        /**
         * Inicializa las dependencias y el estado del componente.
         * @param valorTexto Valor texto
         */
        private Instantanea(final String valorTexto) {
            this.texto = valorTexto;
        }
    }
}

