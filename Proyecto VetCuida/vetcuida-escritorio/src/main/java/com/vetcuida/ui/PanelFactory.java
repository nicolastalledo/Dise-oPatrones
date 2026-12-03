package com.vetcuida.ui;

import com.vetcuida.service.ConsultaDatos;
import com.vetcuida.service.DesparasitacionService;
import com.vetcuida.service.EsperaService;
import com.vetcuida.service.IdentificacionService;
import com.vetcuida.service.NotasClinicasService;
import com.vetcuida.service.PresupuestosService;
import com.vetcuida.service.RecetasService;
import com.vetcuida.service.SignosService;
import com.vetcuida.service.TratamientosService;
import javax.swing.JPanel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Punto de composicion de las vistas; no contiene reglas de negocio.
 */
@Component
@RequiredArgsConstructor
public final class PanelFactory {

    /**
     * Recetas.
     */
    private final RecetasService recetas;

    /**
     * Signos.
     */
    private final SignosService signos;

    /**
     * Desparasitacion.
     */
    private final DesparasitacionService desparasitacion;

    /**
     * Notas.
     */
    private final NotasClinicasService notas;

    /**
     * Identificacion.
     */
    private final IdentificacionService identificacion;

    /**
     * Consultas.
     */
    private final ConsultaDatos consultas;

    /**
     * Tratamientos.
     */
    private final TratamientosService tratamientos;

    /**
     * Espera.
     */
    private final EsperaService espera;

    /**
     * Presupuestos.
     */
    private final PresupuestosService presupuestos;

    /**
     *  Ejecuta la operacion de clinico.
     *  @param modulo Modulo
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public JPanel clinico(final String modulo) {
        return new PanelClinico(recetas, signos, desparasitacion, notas,
                identificacion, consultas, modulo);
    }

    /**
     *  Ejecuta la operacion de operaciones.
     *  @param modulo Modulo
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public JPanel operaciones(final String modulo) {
        return new PanelOperaciones(tratamientos, espera, consultas,
                presupuestos, modulo);
    }
}

