package com.vetcuida.repository.impl;

import com.vetcuida.model.DetalleReceta;
import com.vetcuida.model.Medicamento;
import com.vetcuida.model.Receta;
import com.vetcuida.repository.ConsultasRegistro;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.RecetasRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de recetas repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class RecetasRepositoryJdbc implements RecetasRepository {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     *  Consulta registro1.
     *  @param tabla Tabla
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarRegistro1(final String tabla, final
            long id) {
        return datos.consultar(ConsultasRegistro.porId(tabla, false), id);
    }

    /**
     *  Persiste medicamento2.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarMedicamento2(final Medicamento r) {
        long id = datos.insertar("INSERT INTO "
                + "medicamento(nombre,presentacio" + "n,concentr"
                + "acion) VALUES(?,?,?)", r.getNombre(), r.getPresentacion(), r
                .getConcentracion());
        r.setId(id);
        return id;
    }

    /**
     *  Persiste receta3.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarReceta3(final Receta r) {
        long id = datos.insertar("INSERT INTO "
                + "receta(consulta_id,fecha,obser" + "vaciones) "
                + "VALUES(?,?,?)", r.getConsultaId(), r.getFecha(), r
                .getObservaciones());
        r.setId(id);
        return id;
    }

    /**
     *  Persiste detalle receta4.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarDetalleReceta4(final DetalleReceta r) {
        long id = datos.insertar("INSERT INTO "
                + "detalle_receta(receta_id,medic" + "amento_id,"
                + "dosis,frecuencia,duracion) " + "VALUES(?,?,?,?,?)", r
                .getRecetaId(), r.getMedicamentoId(), r.getDosis(), r
                .getFrecuencia(), r.getDuracion());
        r.setId(id);
        return id;
    }
}

