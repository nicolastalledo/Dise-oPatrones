package com.vetcuida.pattern.singleton;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Properties;

/**
 * Tarifas y politica de turnos cargadas una sola vez y compartidas sin
 * mutacion.
 */
public final class ConfiguracionVetCuida {

    /**
     * Titulo.
     */
    private final String titulo;

    /**
     * Consulta.
     */
    private final BigDecimal consulta;

    /**
     * Analisis.
     */
    private final BigDecimal analisis;

    /**
     * Curacion.
     */
    private final BigDecimal curacion;

    /**
     * Minutos turno.
     */
    private final int minutosTurno;

    /**
     * Inicializa las dependencias y el estado del componente.
     */
    private ConfiguracionVetCuida() {
        Properties propiedades = new Properties();
        try (var archivo = ConfiguracionVetCuida.class
                .getResourceAsStream("/vetcuida.properties")) {
            if (archivo == null) {
                throw new IllegalStateException("Falta vetcuida.properties.");
            }
            propiedades.load(archivo);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la "
                    + "configuracion de " + "VetCuida.", e);
        }
        titulo = propiedades.getProperty("titulo");
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalStateException("Falta el titulo del sistema.");
        }
        consulta = tarifa(propiedades, "precio.consulta");
        analisis = tarifa(propiedades, "precio.analisis");
        curacion = tarifa(propiedades, "precio.curacion");
        minutosTurno = Integer.parseInt(propiedades
                .getProperty("turno.minutos"));
        if (minutosTurno <= 0) {
            throw new IllegalStateException("La duracion del turno debe ser "
                    + "positiva.");
        }
    }

    /**
     * Ejecuta la operacion de tarifa.
     * @param propiedades Propiedades
     * @param nombre Nombre utilizado para identificar el registro
     * @return resultado de la operacion
     */
    private BigDecimal tarifa(final Properties propiedades, final String
            nombre) {
        BigDecimal valor = new BigDecimal(propiedades.getProperty(nombre));
        if (valor.signum() < 0 || valor.scale() > 2) {
            throw new IllegalStateException("Tarifa invalida: " + nombre);
        }
        return valor.setScale(2);
    }

    /**
     * Componente de holder.
     */
    private static final class Holder {

        /**
         * Instancia.
         */
        private static final ConfiguracionVetCuida INSTANCIA = new
                ConfiguracionVetCuida();
    }

    /**
     * Obtiene instance.
     * @return resultado de la operacion
     */
    public static ConfiguracionVetCuida getInstance() {
        return Holder.INSTANCIA;
    }

    /**
     *  Ejecuta la operacion de titulo.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String titulo() {
        return titulo;
    }

    /**
     *  Ejecuta la operacion de precio consulta.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public BigDecimal precioConsulta() {
        return consulta;
    }

    /**
     *  Ejecuta la operacion de precio analisis.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public BigDecimal precioAnalisis() {
        return analisis;
    }

    /**
     *  Ejecuta la operacion de precio curacion.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public BigDecimal precioCuracion() {
        return curacion;
    }

    /**
     *  Ejecuta la operacion de minutos turno.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int minutosTurno() {
        return minutosTurno;
    }
}

