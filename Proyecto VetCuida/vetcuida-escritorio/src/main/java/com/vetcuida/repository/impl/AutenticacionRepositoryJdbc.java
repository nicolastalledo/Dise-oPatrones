package com.vetcuida.repository.impl;

import com.vetcuida.model.Rol;
import com.vetcuida.model.Usuario;
import com.vetcuida.repository.AutenticacionRepository;
import com.vetcuida.repository.DatosRepository;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de autenticacion repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class AutenticacionRepositoryJdbc implements
        AutenticacionRepository {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     *  Consulta activo.
     *  @param nombre Nombre utilizado para identificar el registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Optional<Usuario> buscarActivo(final String nombre) {
        var filas = datos.consultar("SELECT id,nombre,clave_hash,ro"
                + "l,cambio_c" + "lave FROM usuario WHERE " + "nombre=? AND "
                + "activo=TRUE", nombre);
        if (filas.isEmpty()) {
            return Optional.empty();
        }
        var f = filas.get(0);
        Usuario cuenta = Usuario.paraRegistro1((String) f.get("nombre"),
                (String) f.get("clave_hash"), Rol.valueOf((String) f
                .get("rol")), true);
        cuenta.setId(((Number) f.get("id")).longValue());
        cuenta.setCambioClave(Boolean.TRUE.equals(f.get("cambio_clave")));
        return Optional.of(cuenta);
    }
}

