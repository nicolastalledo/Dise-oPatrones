package com.vetcuida.pattern.command;

import com.vetcuida.model.AccionCita;
import com.vetcuida.service.AgendaService;
import lombok.RequiredArgsConstructor;

/**
 * Componente de cambiar cita.
 */
@RequiredArgsConstructor
public final class CambiarCita implements Comando {

    /**
     * Servicio.
     */
    private final AgendaService servicio;

    /**
     * Identificador persistente del registro.
     */
    private final long id;

    /**
     * Accion.
     */
    private final AccionCita accion;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorServicio Valor servicio
     * @param valorId Valor id
     * @param valorAccion Valor accion
     */
    public CambiarCita(final AgendaService valorServicio, final long valorId,
            final String valorAccion) {
        this(valorServicio, valorId, AccionCita.interpretar(valorAccion));
    }

    /**
     *  Ejecuta la operacion de ejecutar.
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void ejecutar() {
        servicio.cambiarCita(id, accion);
    }
}

