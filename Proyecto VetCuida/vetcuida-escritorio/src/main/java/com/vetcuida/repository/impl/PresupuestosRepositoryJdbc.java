package com.vetcuida.repository.impl;

import com.vetcuida.model.DetallePresupuesto;
import com.vetcuida.model.Presupuesto;
import com.vetcuida.model.ServicioVeterinario;
import com.vetcuida.repository.ConsultasRegistro;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.PresupuestosRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de presupuestos repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class PresupuestosRepositoryJdbc implements
        PresupuestosRepository {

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
     *  Consulta membresia2.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarMembresia2(final Object...
            parametros) {
        return datos.consultar("SELECT pl.descuento FROM " + "membresia me "
                + "JOIN plan_membresia pl ON " + "pl.id=me.plan_id WHERE "
                + "me.propietario_id=? AND " + "CURRENT_DATE "
                + "BETWEEN me.inicio AND " + "me.vencimiento", parametros);
    }

    /**
     *  Persiste presupuesto3.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarPresupuesto3(final Presupuesto r) {
        long id = datos.insertar("INSERT INTO "
                + "presupuesto(propietario_id,mas" + "cota_id,fe"
                + "cha,total,descripcion,subtotal" + ",descuento"
                + ") VALUES(?,?,?,?,?,?,?)", r.getPropietarioId(), r
                .getMascotaId(), r.getFecha(), r.getTotal(), r
                .getDescripcion(), r.getSubtotal(), r.getDescuento());
        r.setId(id);
        return id;
    }

    /**
     *  Consulta servicio veterinario4.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarServicioVeterinario4(final
            Object... parametros) {
        return datos.consultar("SELECT id FROM " + "servicio_veterinario "
                + "WHERE nombre=? AND activo=TRUE", parametros);
    }

    /**
     *  Persiste detalle presupuesto5.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarDetallePresupuesto5(final DetallePresupuesto r) {
        long id = datos.insertar("INSERT INTO "
                + "detalle_presupuesto(presupuest" + "o_id,servi"
                + "cio_id,cantidad,precio_unitario) " + "VALUES(?,?,1,?)", r
                .getPresupuestoId(), r.getServicioId(), r.getPrecioUnitario());
        r.setId(id);
        return id;
    }

    /**
     *  Actualiza presupuesto6.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int actualizarPresupuesto6(final Object... parametros) {
        return datos.ejecutar("UPDATE presupuesto SET "
                + "estado='ANULADO',motivo_anulac" + "ion=? "
                + "WHERE id=? AND estado='VIGENTE'", parametros);
    }

    /**
     *  Consulta detalle presupuesto7.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarDetallePresupuesto7(final Object...
            parametros) {
        return datos.consultar("SELECT d.id,s.nombre AS "
                + "servicio,d.cantidad,d.precio_u" + "nitario "
                + "FROM detalle_presupuesto d JOIN "
                + "servicio_veterinario s ON " + "s.id=d.servicio_id WHERE "
                + "presupuesto_id=? ORDER BY d.id", parametros);
    }

    /**
     *  Ejecuta la operacion de servicio activo.
     *  @param nombre Nombre utilizado para identificar el registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Optional<ServicioVeterinario> servicioActivo(final String nombre) {
        return datos.consultar("SELECT id,nombre,precio,activo " + "FROM "
                + "servicio_veterinario WHERE " + "nombre=? AND "
                + "activo=TRUE", nombre).stream().findFirst().map(f -> {
            var v = new ServicioVeterinario();
            v.setId(((Number) f.get("id")).longValue());
            v.setNombre((String) f.get("nombre"));
            v.setPrecio(new BigDecimal(f.get("precio").toString()));
            v.setActivo(Boolean.TRUE.equals(f.get("activo")));
            return v;
        });
    }
}

