package com.vetcuida.repository.impl;

import com.vetcuida.model.Cita;
import com.vetcuida.model.ConsultaVeterinaria;
import com.vetcuida.repository.AgendaRepository;
import com.vetcuida.repository.ConsultasRegistro;
import com.vetcuida.repository.DatosRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de agenda repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class AgendaRepositoryJdbc implements AgendaRepository {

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
     *  Ejecuta la operacion de bloquear veterinario.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> bloquearVeterinario(final long id) {
        return datos.consultar("SELECT id FROM veterinario " + "WHERE id=? "
                + "FOR UPDATE", id);
    }

    /**
     *  Ejecuta la operacion de bloquear mascota.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> bloquearMascota(final long id) {
        return datos.consultar("SELECT id FROM mascota WHERE "
                + "id=? FOR UPDATE", id);
    }

    /**
     *  Consulta cruces.
     *  @param veterinario Veterinario
     *  @param mascota Mascota
     *  @param desde Desde
     *  @param hasta Hasta
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarCruces(final long veterinario,
            final long mascota, final LocalDateTime desde, final LocalDateTime
            hasta) {
        return datos.consultar("SELECT id FROM cita WHERE "
                + "estado<>'CANCELADA' AND " + "(veterinario_id=? OR "
                + "mascota_id=?) AND " + "fecha>? AND fecha<?", veterinario,
                mascota, desde, hasta);
    }

    /**
     *  Persiste cita.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarCita(final Cita r) {
        long id = datos.insertar("INSERT INTO "
                + "cita(mascota_id,veterinario_id" + ",fecha,mot"
                + "ivo) VALUES(?,?,?,?)", r.getMascotaId(), r
                .getVeterinarioId(), r.getFecha(), r.getMotivo());
        r.setId(id);
        return id;
    }

    /**
     *  Consulta estado.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarEstado(final long id) {
        return datos.consultar("SELECT estado FROM cita WHERE id=?", id);
    }

    /**
     *  Ejecuta la operacion de cambiar estado.
     *  @param siguiente Siguiente
     *  @param id Identificador persistente del registro
     *  @param anterior Anterior
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int cambiarEstado(final String siguiente, final long id, final
            String anterior) {
        return datos.ejecutar("UPDATE cita SET estado=? WHERE " + "id=? AND "
                + "estado=?", siguiente, id, anterior);
    }

    /**
     *  Ejecuta la operacion de bloquear cita.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> bloquearCita(final long id) {
        return datos.consultar("SELECT * FROM cita WHERE id=? "
                + "FOR UPDATE", id);
    }

    /**
     *  Ejecuta la operacion de bloquear veterinario seleccionado.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> bloquearVeterinarioSeleccionado(final
            long id) {
        return datos.consultar("SELECT id FROM veterinario " + "WHERE id=? "
                + "FOR UPDATE", id);
    }

    /**
     *  Ejecuta la operacion de bloquear mascota seleccionada.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> bloquearMascotaSeleccionada(final long
            id) {
        return datos.consultar("SELECT id FROM mascota WHERE "
                + "id=? FOR UPDATE", id);
    }

    /**
     *  Consulta cruces excepto.
     *  @param id Identificador persistente del registro
     *  @param mascota Mascota
     *  @param veterinario Veterinario
     *  @param desde Desde
     *  @param hasta Hasta
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarCrucesExcepto(final long id, final
            long mascota, final long veterinario, final LocalDateTime desde,
            final LocalDateTime hasta) {
        return datos.consultar("SELECT id FROM cita WHERE " + "id<>? AND "
                + "estado<>'CANCELADA' AND " + "(mascota_id=? OR "
                + "veterinario_id=?) AND fecha>? AND " + "fecha<?", id, mascota,
                veterinario, desde, hasta);
    }

    /**
     *  Ejecuta la operacion de reprogramar.
     *  @param fecha Fecha
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int reprogramar(final LocalDateTime fecha, final long id) {
        return datos.ejecutar("UPDATE cita SET "
                + "fecha=?,estado='PROGRAMADA' " + "WHERE id=?", fecha, id);
    }

    /**
     *  Ejecuta la operacion de bloquear cita para atender.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> bloquearCitaParaAtender(final long id) {
        return datos.consultar("SELECT * FROM cita WHERE id=? "
                + "FOR UPDATE", id);
    }

    /**
     *  Persiste consulta.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarConsulta(final ConsultaVeterinaria r) {
        long id = datos.insertar("INSERT INTO "
                + "consulta_veterinaria(cita_id,m" + "ascota_id,"
                + "veterinario_id,fecha,motivo,di" + "agnostico,"
                + "indicaciones) VALUES(?,?,?,?,?,?,?)", r.getCitaId(), r
                .getMascotaId(), r.getVeterinarioId(), r.getFecha(), r
                .getMotivo(), r.getDiagnostico(), r.getIndicaciones());
        r.setId(id);
        return id;
    }

    /**
     *  Ejecuta la operacion de marcar atendida.
     *  @param estado Estado
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int marcarAtendida(final String estado, final long id) {
        return datos.ejecutar("UPDATE cita SET estado=? WHERE id=?", estado,
                id);
    }
}

