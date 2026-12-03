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
public final class Desparasitacion {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Mascota id.
     */
    private Long mascotaId;

    /**
     * Veterinario id.
     */
    private Long veterinarioId;

    /**
     * Producto.
     */
    private String producto;

    /**
     * Aplicacion.
     */
    private LocalDate aplicacion;

    /**
     * Proxima dosis.
     */
    private LocalDate proximaDosis;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorMascotaId Valor mascota id
     * @param valorVeterinarioId Valor veterinario id
     * @param valorProducto Valor producto
     * @param valorAplicacion Valor aplicacion
     * @param valorProximaDosis Valor proxima dosis
     * @return resultado de la operacion
     */
    public static Desparasitacion paraRegistro1(final Long valorMascotaId,
            final Long valorVeterinarioId, final String valorProducto, final
            LocalDate valorAplicacion, final LocalDate valorProximaDosis) {
        var r = new Desparasitacion();
        r.setMascotaId(valorMascotaId);
        r.setVeterinarioId(valorVeterinarioId);
        r.setProducto(valorProducto);
        r.setAplicacion(valorAplicacion);
        r.setProximaDosis(valorProximaDosis);
        return r;
    }
}

