package com.vetcuida.repository.impl;

import com.vetcuida.model.PlanMembresia;
import com.vetcuida.model.Vacuna;
import com.vetcuida.repository.CatalogosRepository;
import com.vetcuida.repository.DatosRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de catalogos repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class CatalogosRepositoryJdbc implements CatalogosRepository {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     *  Persiste vacuna1.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarVacuna1(final Vacuna r) {
        long id = datos.insertar("INSERT INTO vacuna(nombre,especie) "
                + "VALUES(?,?)", r.getNombre(), r.getEspecie());
        r.setId(id);
        return id;
    }

    /**
     *  Consulta plan membresia2.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarPlanMembresia2(final Object...
            parametros) {
        return datos.consultar("SELECT id FROM plan_membresia "
                + "WHERE nombre=?", parametros);
    }

    /**
     *  Persiste plan membresia3.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarPlanMembresia3(final PlanMembresia r) {
        long id = datos.insertar("INSERT INTO "
                + "plan_membresia(nombre,descuent" + "o,priorida"
                + "d) VALUES(?,?,?)", r.getNombre(), r.getDescuento(), r
                .getPrioridad());
        r.setId(id);
        return id;
    }

    /**
     *  Consulta vacuna4.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarVacuna4(final Object... parametros) {
        return datos.consultar("SELECT id,nombre,especie FROM " + "vacuna "
                + "ORDER BY nombre");
    }

    /**
     *  Consulta plan membresia5.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarPlanMembresia5(final Object...
            parametros) {
        return datos.consultar("SELECT id,nombre,descuento,pri" + "oridad "
                + "FROM plan_membresia ORDER BY " + "prioridad");
    }

    /**
     *  Actualiza vacuna6.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int actualizarVacuna6(final Object... parametros) {
        return datos.ejecutar("UPDATE vacuna SET " + "nombre=?,especie=? "
                + "WHERE id=?", parametros);
    }

    /**
     *  Consulta plan membresia7.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarPlanMembresia7(final Object...
            parametros) {
        return datos.consultar("SELECT id FROM plan_membresia " + "WHERE "
                + "nombre=? AND id<>?", parametros);
    }

    /**
     *  Actualiza plan membresia8.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int actualizarPlanMembresia8(final Object... parametros) {
        return datos.ejecutar("UPDATE plan_membresia SET "
                + "nombre=?,descuento=?,prioridad" + "=? WHERE " + "id=?",
                parametros);
    }
}

