package com.vetcuida.model;

import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Componente de correccion clinica.
 */
@Getter
@Setter
@NoArgsConstructor
public final class CorreccionClinica {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Consulta id.
     */
    private Long consultaId;

    /**
     * Nombre de la cuenta que realiza la operacion.
     */
    private String usuario;

    /**
     * Fecha.
     */
    private LocalDateTime fecha;

    /**
     * Motivo.
     */
    private String motivo;

    /**
     * Nota.
     */
    private String nota;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorConsultaId Valor consulta id
     * @param valorUsuario Valor usuario
     * @param valorFecha Valor fecha
     * @param valorMotivo Valor motivo
     * @param valorNota Valor nota
     * @return resultado de la operacion
     */
    public static CorreccionClinica paraRegistro1(final Long valorConsultaId,
            final String valorUsuario, final LocalDateTime valorFecha, final
            String valorMotivo, final String valorNota) {
        var r = new CorreccionClinica();
        r.setConsultaId(valorConsultaId);
        r.setUsuario(valorUsuario);
        r.setFecha(valorFecha);
        r.setMotivo(valorMotivo);
        r.setNota(valorNota);
        return r;
    }
}

