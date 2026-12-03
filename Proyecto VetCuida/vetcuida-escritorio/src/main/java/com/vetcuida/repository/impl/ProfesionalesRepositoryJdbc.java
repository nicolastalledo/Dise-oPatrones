package com.vetcuida.repository.impl;

import com.vetcuida.model.Especialidad;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.ProfesionalesRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de profesionales repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class ProfesionalesRepositoryJdbc implements
        ProfesionalesRepository {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     *  Consulta veterinario1.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarVeterinario1(final Object...
            parametros) {
        return datos.consultar("SELECT v.id,v.nombres,v.colegi" + "atura,v.es"
                + "pecialidad_id,e.nombre AS " + "especialidad "
                + "FROM veterinario v LEFT JOIN " + "especialidad e ON "
                + "e.id=v.especialidad_id " + "ORDER BY v.nombres");
    }

    /**
     *  Consulta especialidad2.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarEspecialidad2(final Object...
            parametros) {
        return datos.consultar("SELECT id,nombre,descripcion FROM "
                + "especialidad ORDER BY nombre");
    }

    /**
     *  Consulta especialidad3.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarEspecialidad3(final Object...
            parametros) {
        return datos.consultar("SELECT id FROM especialidad "
                + "WHERE nombre=?", parametros);
    }

    /**
     *  Persiste especialidad4.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarEspecialidad4(final Especialidad r) {
        long id = datos.insertar("INSERT INTO "
                + "especialidad(nombre,descripcion) " + "VALUES(?,?)", r
                .getNombre(), r.getDescripcion());
        r.setId(id);
        return id;
    }

    /**
     *  Consulta especialidad5.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarEspecialidad5(final Object...
            parametros) {
        return datos.consultar("SELECT id FROM especialidad " + "WHERE id=?",
                parametros);
    }

    /**
     *  Consulta veterinario6.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarVeterinario6(final Object...
            parametros) {
        return datos.consultar("SELECT id FROM veterinario WHERE "
                + "colegiatura=? AND id<>?", parametros);
    }

    /**
     *  Actualiza veterinario7.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int actualizarVeterinario7(final Object... parametros) {
        return datos.ejecutar("UPDATE veterinario SET "
                + "nombres=?,colegiatura=?,especi" + "alidad_id="
                + "? WHERE id=?", parametros);
    }
}

