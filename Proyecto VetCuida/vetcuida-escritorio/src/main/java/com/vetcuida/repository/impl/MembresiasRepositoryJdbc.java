package com.vetcuida.repository.impl;

import com.vetcuida.model.HistorialMembresia;
import com.vetcuida.model.Membresia;
import com.vetcuida.repository.ConsultasRegistro;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.MembresiasRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de membresias repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class MembresiasRepositoryJdbc implements MembresiasRepository {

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
     *  Actualiza membresia2.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int actualizarMembresia2(final Membresia r) {
        return datos.ejecutar("MERGE INTO " + "membresia(propietario_id,plan_"
                + "id,inicio," + "vencimiento) KEY(propietario_id) "
                + "VALUES(?,?,?,?)", r.getPropietarioId(), r.getPlanId(), r
                .getInicio(), r.getVencimiento());
    }

    /**
     *  Persiste historial membresia3.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarHistorialMembresia3(final HistorialMembresia r) {
        long id = datos.insertar("INSERT INTO "
                + "membresia_historial(propietari" + "o_id,plan_"
                + "id,inicio,vencimiento,registrada) " + "VALUES(?,?,?,?,?)", r
                .getPropietarioId(), r.getPlanId(), r.getInicio(), r
                .getVencimiento(), r.getRegistrada());
        r.setId(id);
        return id;
    }

    /**
     *  Consulta membresia4.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarMembresia4(final Object...
            parametros) {
        return datos.consultar("SELECT p.descuento FROM "
                + "membresia m JOIN " + "plan_membresia p ON "
                + "p.id=m.plan_id WHERE " + "m.propietario_id=? AND "
                + "CURRENT_DATE " + "BETWEEN m.inicio AND m.vencimiento",
                parametros);
    }
}

