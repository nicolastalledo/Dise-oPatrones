package com.vetcuida.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad de dominio. Lombok genera acceso a campos y constructor vacio.
 */
@Getter
@Setter
@NoArgsConstructor
public final class Veterinario {

    /**
     * Identificador persistente del registro.
     */
    private Long id;

    /**
     * Usuario id.
     */
    private Long usuarioId;

    /**
     * Nombres.
     */
    private String nombres;

    /**
     * Colegiatura.
     */
    private String colegiatura;

    /**
     * Especialidad id.
     */
    private Long especialidadId;

    /**
     * Construye los datos de una operacion antes de persistirlos.
     * @param valorUsuarioId Valor usuario id
     * @param valorNombres Valor nombres
     * @return resultado de la operacion
     */
    public static Veterinario paraRegistro1(final Long valorUsuarioId, final
            String valorNombres) {
        var r = new Veterinario();
        r.setUsuarioId(valorUsuarioId);
        r.setNombres(valorNombres);
        return r;
    }
}

