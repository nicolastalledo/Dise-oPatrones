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
public final class SolicitudEspera {

    /**
     * Estado.
     */
    private String estado;

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Mascota id.
     */
    private Long mascotaId;

    /**
     * Ingreso.
     */
    private LocalDateTime ingreso;

    /**
     * Urgente.
     */
    private boolean urgente;

    /**
     * Prioridad.
     */
    private Integer prioridad;

    /**
     * Motivo.
     */
    private String motivo;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorMascotaId Valor mascota id
     * @param valorIngreso Valor ingreso
     * @param valorUrgente Valor urgente
     * @param valorPrioridad Valor prioridad
     * @param valorMotivo Valor motivo
     * @param valorEstado Valor estado
     * @return resultado de la operacion
     */
    public static SolicitudEspera paraRegistro1(final Long valorMascotaId,
            final LocalDateTime valorIngreso, final boolean valorUrgente,
            final Integer valorPrioridad, final String valorMotivo, final
            String valorEstado) {
        var r = new SolicitudEspera();
        r.setMascotaId(valorMascotaId);
        r.setIngreso(valorIngreso);
        r.setUrgente(valorUrgente);
        r.setPrioridad(valorPrioridad);
        r.setMotivo(valorMotivo);
        r.setEstado(valorEstado);
        return r;
    }
}

