package com.vetcuida.model;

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
public final class ChipIdentificacion {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Mascota id.
     */
    private Long mascotaId;

    /**
     * Numero.
     */
    private String numero;

    /**
     * Fecha implantacion.
     */
    private LocalDate fechaImplantacion;
}

