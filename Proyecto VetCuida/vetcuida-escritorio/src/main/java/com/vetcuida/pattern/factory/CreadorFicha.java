package com.vetcuida.pattern.factory;

import com.vetcuida.pattern.bridge.Documento;
import com.vetcuida.pattern.bridge.FichaPaciente;
import com.vetcuida.pattern.bridge.Representacion;

/**
 * Componente de creador ficha.
 */
public final class CreadorFicha extends CreadorDocumento {

    /**
     *  Ejecuta la operacion de crear.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Documento crear(final Representacion r) {
        return new FichaPaciente(r);
    }
}

