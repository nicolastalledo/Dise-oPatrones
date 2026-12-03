package com.vetcuida.repository.impl;

import com.vetcuida.model.ChipIdentificacion;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.IdentificacionRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de identificacion repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class IdentificacionRepositoryJdbc implements
        IdentificacionRepository {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     * Ejecuta la operacion de convertir.
     * @param f F
     * @return resultado de la operacion
     */
    private ChipIdentificacion convertir(final Map<String, Object> f) {
        var c = new ChipIdentificacion();
        c.setId(((Number) f.get("id")).longValue());
        c.setMascotaId(((Number) f.get("mascota_id")).longValue());
        c.setNumero(f.get("numero").toString());
        c.setFechaImplantacion(f.get("fecha_implantacion") == null ? null
                : LocalDate.parse(f.get("fecha_implantacion").toString()));
        return c;
    }

    /**
     *  Ejecuta la operacion de de mascota.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Optional<ChipIdentificacion> deMascota(final long id) {
        return datos.consultar("SELECT * FROM " + "chip_identificacion WHERE "
                + "mascota_id=?", id).stream().findFirst().map(this::convertir);
    }

    /**
     *  Ejecuta la operacion de mascota de numero.
     *  @param numero Numero
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Optional<Long> mascotaDeNumero(final String numero) {
        return datos.consultar("SELECT mascota_id FROM "
                + "chip_identificacion WHERE numero=?", numero).stream()
                .findFirst().map(f -> ((Number) f.get("mascota_id"))
                .longValue());
    }

    /**
     *  Ejecuta la operacion de listar.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<ChipIdentificacion> listar() {
        return datos.consultar("SELECT * FROM " + "chip_identificacion ORDER "
                + "BY mascota_id").stream().map(this::convertir).toList();
    }

    /**
     *  Persiste .
     *  @param c C
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void guardar(final ChipIdentificacion c) {
        datos.ejecutar("MERGE INTO " + "chip_identificacion(mascota_id"
                + ",numero,fe" + "cha_implantacion) KEY(mascota_id) "
                + "VALUES(?,?,?)", c.getMascotaId(), c.getNumero(), c
                .getFechaImplantacion());
    }
}

