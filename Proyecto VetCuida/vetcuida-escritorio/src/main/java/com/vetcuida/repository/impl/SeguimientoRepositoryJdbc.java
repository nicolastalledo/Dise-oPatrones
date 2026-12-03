package com.vetcuida.repository.impl;

import com.vetcuida.model.Diagnostico;
import com.vetcuida.model.Recordatorio;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.SeguimientoRepository;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de seguimiento repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class SeguimientoRepositoryJdbc implements SeguimientoRepository {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     *  Persiste .
     *  @param d D
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardar(final Diagnostico d) {
        long id = datos.insertar("INSERT INTO "
                + "diagnostico(consulta_id,descri" + "pcion,codi"
                + "go) VALUES(?,?,?)", d.getConsultaId(), d.getDescripcion(), d
                .getCodigo());
        d.setId(id);
        return id;
    }

    /**
     *  Persiste .
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardar(final Recordatorio r) {
        long id = datos.insertar("INSERT INTO "
                + "recordatorio(mascota_id,descri" + "pcion,fech"
                + "a,atendido) VALUES(?,?,?,?)", r.getMascotaId(), r
                .getDescripcion(), r.getFecha(), r.isAtendido());
        r.setId(id);
        return id;
    }

    /**
     *  Ejecuta la operacion de diagnosticos.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Diagnostico> diagnosticos() {
        return datos.consultar("SELECT * FROM diagnostico "
                + "ORDER BY id DESC").stream().map(f -> {
            var d = new Diagnostico();
            d.setId(((Number) f.get("id")).longValue());
            d.setConsultaId(((Number) f.get("consulta_id")).longValue());
            d.setDescripcion((String) f.get("descripcion"));
            d.setCodigo((String) f.get("codigo"));
            return d;
        }).toList();
    }

    /**
     *  Ejecuta la operacion de recordatorios.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Recordatorio> recordatorios() {
        return datos.consultar("SELECT * FROM recordatorio " + "ORDER BY "
                + "atendido,fecha,id").stream().map(f -> {
            var r = new Recordatorio();
            r.setId(((Number) f.get("id")).longValue());
            r.setMascotaId(((Number) f.get("mascota_id")).longValue());
            r.setDescripcion((String) f.get("descripcion"));
            Object fecha = f.get("fecha");
            r.setFecha(fecha == null ? null : fecha instanceof Date d ? d
                    .toLocalDate() : (LocalDate) fecha);
            r.setAtendido(Boolean.TRUE.equals(f.get("atendido")));
            return r;
        }).toList();
    }

    /**
     *  Ejecuta la operacion de consulta existe.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public boolean consultaExiste(final long id) {
        return !datos.consultar("SELECT id FROM " + "consulta_veterinaria "
                + "WHERE id=?", id).isEmpty();
    }

    /**
     *  Ejecuta la operacion de mascota existe.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public boolean mascotaExiste(final long id) {
        return !datos.consultar("SELECT id FROM mascota WHERE id=?", id)
                .isEmpty();
    }

    /**
     *  Ejecuta la operacion de atender.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int atender(final long id) {
        return datos.ejecutar("UPDATE recordatorio SET " + "atendido=TRUE "
                + "WHERE id=? AND atendido=FALSE", id);
    }
}

