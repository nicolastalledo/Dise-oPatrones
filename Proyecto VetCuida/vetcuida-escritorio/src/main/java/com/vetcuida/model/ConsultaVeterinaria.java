package com.vetcuida.model;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad de dominio. Lombok genera acceso a campos y constructor vacio.
 */
@Getter
@Setter
@NoArgsConstructor
public final class ConsultaVeterinaria {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Cita id.
     */
    private Long citaId;

    /**
     * Mascota id.
     */
    private Long mascotaId;

    /**
     * Veterinario id.
     */
    private Long veterinarioId;

    /**
     * Fecha.
     */
    private LocalDateTime fecha;

    /**
     * Motivo.
     */
    private String motivo;

    /**
     * Diagnostico.
     */
    private String diagnostico;

    /**
     * Indicaciones.
     */
    private String indicaciones;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorCitaId Valor cita id
     * @param valorMascotaId Valor mascota id
     * @param valorVeterinarioId Valor veterinario id
     * @param valorFecha Valor fecha
     * @param valorMotivo Valor motivo
     * @param valorDiagnostico Valor diagnostico
     * @param valorIndicaciones Valor indicaciones
     * @return resultado de la operacion
     */
    public static ConsultaVeterinaria paraRegistro1(final Long valorCitaId,
            final Long valorMascotaId, final Long valorVeterinarioId, final
            LocalDateTime valorFecha, final String valorMotivo, final String
            valorDiagnostico, final String valorIndicaciones) {
        var r = new ConsultaVeterinaria();
        r.setCitaId(valorCitaId);
        r.setMascotaId(valorMascotaId);
        r.setVeterinarioId(valorVeterinarioId);
        r.setFecha(valorFecha);
        r.setMotivo(valorMotivo);
        r.setDiagnostico(valorDiagnostico);
        r.setIndicaciones(valorIndicaciones);
        return r;
    }

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorMascotaId Valor mascota id
     * @param valorVeterinarioId Valor veterinario id
     * @param valorFecha Valor fecha
     * @param valorMotivo Valor motivo
     * @param valorDiagnostico Valor diagnostico
     * @param valorIndicaciones Valor indicaciones
     * @return resultado de la operacion
     */
    public static ConsultaVeterinaria paraRegistro2(final Long valorMascotaId,
            final Long valorVeterinarioId, final LocalDateTime valorFecha,
            final String valorMotivo, final String valorDiagnostico, final
            String valorIndicaciones) {
        var r = new ConsultaVeterinaria();
        r.setMascotaId(valorMascotaId);
        r.setVeterinarioId(valorVeterinarioId);
        r.setFecha(valorFecha);
        r.setMotivo(valorMotivo);
        r.setDiagnostico(valorDiagnostico);
        r.setIndicaciones(valorIndicaciones);
        return r;
    }
}

