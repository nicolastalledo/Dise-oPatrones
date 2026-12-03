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
public final class RegistroVacunacion {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Mascota id.
     */
    private Long mascotaId;

    /**
     * Vacuna id.
     */
    private Long vacunaId;

    /**
     * Veterinario id.
     */
    private Long veterinarioId;

    /**
     * Aplicacion.
     */
    private LocalDate aplicacion;

    /**
     * Proxima dosis.
     */
    private LocalDate proximaDosis;

    /**
     * Lote.
     */
    private String lote;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorMascotaId Valor mascota id
     * @param valorVacunaId Valor vacuna id
     * @param valorVeterinarioId Valor veterinario id
     * @param valorAplicacion Valor aplicacion
     * @param valorProximaDosis Valor proxima dosis
     * @param valorLote Valor lote
     * @return resultado de la operacion
     */
    public static RegistroVacunacion paraRegistro1(final Long valorMascotaId,
            final Long valorVacunaId, final Long valorVeterinarioId, final
            LocalDate valorAplicacion, final LocalDate valorProximaDosis,
            final String valorLote) {
        var r = new RegistroVacunacion();
        r.setMascotaId(valorMascotaId);
        r.setVacunaId(valorVacunaId);
        r.setVeterinarioId(valorVeterinarioId);
        r.setAplicacion(valorAplicacion);
        r.setProximaDosis(valorProximaDosis);
        r.setLote(valorLote);
        return r;
    }
}

