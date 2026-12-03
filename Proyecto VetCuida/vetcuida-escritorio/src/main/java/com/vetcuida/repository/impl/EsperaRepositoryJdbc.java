package com.vetcuida.repository.impl;

import com.vetcuida.model.SolicitudEspera;
import com.vetcuida.repository.ConsultasRegistro;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.EsperaRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de espera repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class EsperaRepositoryJdbc implements EsperaRepository {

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
        return datos.consultar(ConsultasRegistro.porId(tabla, true), id);
    }

    /**
     *  Consulta mascota2.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarMascota2(final Object...
            parametros) {
        return datos.consultar("SELECT id FROM mascota WHERE "
                + "id=? FOR UPDATE", parametros);
    }

    /**
     *  Consulta solicitud espera3.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarSolicitudEspera3(final Object...
            parametros) {
        return datos.consultar("SELECT id FROM " + "solicitud_espera WHERE "
                + "mascota_id=? AND estado='PENDIENTE'", parametros);
    }

    /**
     *  Persiste solicitud espera4.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarSolicitudEspera4(final SolicitudEspera r) {
        long id = datos.insertar("INSERT INTO "
                + "solicitud_espera(mascota_id,in" + "greso,urge"
                + "nte,prioridad,motivo,estado) "
                + "VALUES(?,?,?,0,?,'PENDIENTE')", r.getMascotaId(), r
                .getIngreso(), r.isUrgente(), r.getMotivo());
        r.setId(id);
        return id;
    }

    /**
     *  Actualiza solicitud espera5.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int actualizarSolicitudEspera5(final Object... parametros) {
        return datos.ejecutar("UPDATE solicitud_espera SET "
                + "estado='ATENDIDA' WHERE id=? AND " + "estado='PENDIENTE'",
                parametros);
    }
}

