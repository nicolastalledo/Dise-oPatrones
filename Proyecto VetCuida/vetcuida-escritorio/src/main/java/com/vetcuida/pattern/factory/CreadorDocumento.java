package com.vetcuida.pattern.factory;

import com.vetcuida.pattern.bridge.Documento;
import com.vetcuida.pattern.bridge.Representacion;

/**
 * Componente de creador documento.
 */
public abstract class CreadorDocumento {

    /**
     * Ejecuta la operacion de crear.
     * @param r R
     * @return resultado de la operacion
     */
    public abstract Documento crear(Representacion r);

    /**
     *  Ejecuta la operacion de emitir.
     *  @param r R
     *  @param contenido Contenedor del modulo seleccionado
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String emitir(final Representacion r, final String contenido) {
        return crear(r).generar(contenido);
    }
}

