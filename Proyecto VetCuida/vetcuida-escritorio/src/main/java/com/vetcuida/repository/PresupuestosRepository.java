package com.vetcuida.repository;

import com.vetcuida.model.DetallePresupuesto;
import com.vetcuida.model.Presupuesto;
import com.vetcuida.model.ServicioVeterinario;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface PresupuestosRepository {

    /**
     * Consulta registro1.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarRegistro1(String tabla, long id);

    /**
     * Consulta membresia2.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarMembresia2(Object... parametros);

    /**
     * Persiste presupuesto3.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarPresupuesto3(Presupuesto registro);

    /**
     * Consulta servicio veterinario4.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarServicioVeterinario4(Object... parametros);

    /**
     * Persiste detalle presupuesto5.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarDetallePresupuesto5(DetallePresupuesto registro);

    /**
     * Actualiza presupuesto6.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    int actualizarPresupuesto6(Object... parametros);

    /**
     * Consulta detalle presupuesto7.
     * @param parametros Parametros
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarDetallePresupuesto7(Object... parametros);

    /**
     * Ejecuta la operacion de servicio activo.
     * @param nombre Nombre utilizado para identificar el registro
     * @return resultado de la operacion
     */
    Optional<ServicioVeterinario> servicioActivo(String nombre);
}

