package com.vetcuida.pattern.factory;

import com.vetcuida.pattern.bridge.ConstanciaAtencion;
import com.vetcuida.pattern.bridge.Documento;
import com.vetcuida.pattern.bridge.Representacion;

/**
 * Componente de creador constancia.
 */
public final class CreadorConstancia extends CreadorDocumento {

    /**
     *  Ejecuta la operacion de crear.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Documento crear(final Representacion r) {
        return new ConstanciaAtencion(r);
    }
}

