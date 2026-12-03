package com.vetcuida.service;

import java.nio.file.Path;

/**
 * Componente de respaldo service.
 */
public interface RespaldoService {

    /**
     * Ejecuta la operacion de crear.
     * @param destino Destino
     */
    void crear(Path destino);
}

