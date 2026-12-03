package com.vetcuida.service;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.repository.AutenticacionRepository;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.impl.AutenticacionRepositoryJdbc;
import com.vetcuida.security.Claves;
import com.vetcuida.security.Sesion;
import java.util.Arrays;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de autenticacion service.
 */
@Service
public final class AutenticacionService {

    /**
     * Puerto de persistencia del modulo.
     */
    private final AutenticacionRepository repositorio;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorRepositorio Valor repositorio
     * @param valorSesion Valor sesion
     */
    @Autowired
    public AutenticacionService(final AutenticacionRepository
            valorRepositorio, final Sesion valorSesion) {
        this.repositorio = valorRepositorio;
        this.sesion = valorSesion;
    }

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param datos Acceso JDBC compartido y contexto transaccional
     * @param valorSesion Valor sesion
     */
    public AutenticacionService(final DatosRepository datos, final Sesion
            valorSesion) {
        this(new AutenticacionRepositoryJdbc(datos), valorSesion);
    }

    /**
     *  Ejecuta la operacion de ingresar.
     *  @param usuario Nombre de la cuenta que realiza la operacion
     *  @param clave Clave
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void ingresar(final String usuario, final char[] clave) {
        sesion.cerrar();
        try {
            var cuenta = repositorio.buscarActivo(usuario == null ? ""
                    : usuario.strip());
            if (cuenta.isEmpty() || clave == null || !Claves.coincide(clave,
                    cuenta.get().getClaveHash())) {
                throw new ReglaNegocioException("Usuario o clave incorrectos.");
            }
            var usuarioActivo = cuenta.get();
            sesion.iniciar(usuarioActivo.getNombre(), usuarioActivo.getRol());
            sesion.requerirCambioClave(usuarioActivo.isCambioClave());
        } finally {
            if (clave != null) {
                Arrays.fill(clave, '\0');
            }
        }
    }
}

