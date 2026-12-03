package com.vetcuida.repository.impl;

import com.vetcuida.model.Usuario;
import com.vetcuida.model.Veterinario;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.UsuariosRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de usuarios repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class UsuariosRepositoryJdbc implements UsuariosRepository {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     *  Consulta usuario1.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarUsuario1(final Object...
            parametros) {
        return datos.consultar("SELECT id,nombre,rol,activo "
                + "FROM usuario " + "ORDER BY nombre");
    }

    /**
     *  Consulta usuario2.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarUsuario2(final Object...
            parametros) {
        return datos.consultar("SELECT id FROM usuario WHERE " + "nombre=?",
                parametros);
    }

    /**
     *  Persiste usuario3.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarUsuario3(final Usuario r) {
        long id = datos.insertar("INSERT INTO "
                + "usuario(nombre,clave_hash,rol," + "activo) "
                + "VALUES(?,?,?,TRUE)", r.getNombre(), r.getClaveHash(), r
                .getRol().name());
        r.setId(id);
        return id;
    }

    /**
     *  Persiste veterinario4.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarVeterinario4(final Veterinario r) {
        long id = datos.insertar("INSERT INTO "
                + "veterinario(usuario_id,nombres) " + "VALUES(?,?)", r
                .getUsuarioId(), r.getNombres());
        r.setId(id);
        return id;
    }

    /**
     *  Consulta usuario5.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarUsuario5(final Object...
            parametros) {
        return datos.consultar("SELECT nombre FROM usuario " + "WHERE id=? "
                + "FOR UPDATE", parametros);
    }

    /**
     *  Actualiza usuario6.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int actualizarUsuario6(final Object... parametros) {
        return datos.ejecutar("UPDATE usuario SET activo=? " + "WHERE id=?",
                parametros);
    }

    /**
     *  Consulta usuario7.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarUsuario7(final Object...
            parametros) {
        return datos.consultar("SELECT id,clave_hash FROM " + "usuario WHERE "
                + "nombre=? AND activo=TRUE", parametros);
    }

    /**
     *  Actualiza usuario8.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public int actualizarUsuario8(final Object... parametros) {
        return datos.ejecutar("UPDATE usuario SET "
                + "clave_hash=?,cambio_clave=FALS" + "E WHERE " + "id=?",
                parametros);
    }
}

