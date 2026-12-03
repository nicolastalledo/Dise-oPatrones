package com.vetcuida.repository;

import com.vetcuida.model.DetalleReceta;
import com.vetcuida.model.Medicamento;
import com.vetcuida.model.Receta;
import java.util.List;
import java.util.Map;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface RecetasRepository {

    /**
     * Consulta registro1.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarRegistro1(String tabla, long id);

    /**
     * Persiste medicamento2.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarMedicamento2(Medicamento registro);

    /**
     * Persiste receta3.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarReceta3(Receta registro);

    /**
     * Persiste detalle receta4.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarDetalleReceta4(DetalleReceta registro);
}

