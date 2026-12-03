package com.vetcuida.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad de dominio. Lombok genera acceso a campos y constructor vacio.
 */
@Getter
@Setter
@NoArgsConstructor
public final class Mascota {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Propietario id.
     */
    private Long propietarioId;

    /**
     * Nombre utilizado para identificar el registro.
     */
    private String nombre;

    /**
     * Especie.
     */
    private String especie;

    /**
     * Raza.
     */
    private String raza;

    /**
     * Nacimiento.
     */
    private LocalDate nacimiento;

    /**
     * Peso.
     */
    private BigDecimal peso;

    /**
     * Nacimiento estimado.
     */
    private boolean nacimientoEstimado;

    /**
     * Sexo.
     */
    private String sexo;

    /**
     * Color.
     */
    private String color;

    /**
     * Esterilizado.
     */
    private boolean esterilizado;

    /**
     * Alergias.
     */
    private String alergias;

    /**
     * Observaciones.
     */
    private String observaciones;

    /**
     * Especie detalle.
     */
    private String especieDetalle;

    /**
     *  Obtiene especie visible.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String getEspecieVisible() {
        return "OTRO".equals(especie) && especieDetalle != null
                && !especieDetalle.isBlank() ? especieDetalle : especie;
    }
}

