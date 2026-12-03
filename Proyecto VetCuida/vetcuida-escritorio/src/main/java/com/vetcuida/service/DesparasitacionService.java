package com.vetcuida.service;

import java.time.LocalDate;

/**
 * Contrato de un caso de uso o modulo; no expone infraestructura.
 */
public interface DesparasitacionService {

    /**
     * Ejecuta la operacion de desparasitar.
     * @param mascota Mascota
     * @param veterinario Veterinario
     * @param producto Producto
     * @param aplicacion Aplicacion
     * @param proxima Proxima
     * @return resultado de la operacion
     */
    long desparasitar(long mascota, long veterinario, String producto,
            LocalDate aplicacion, LocalDate proxima);
}

