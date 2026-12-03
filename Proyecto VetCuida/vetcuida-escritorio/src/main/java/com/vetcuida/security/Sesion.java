package com.vetcuida.security;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.Rol;
import java.util.Arrays;
import org.springframework.stereotype.Component;

/**
 * Componente de sesion.
 */
@Component
public final class Sesion {

    /**
     * Nombre de la cuenta que realiza la operacion.
     */
    private volatile String usuario;

    /**
     * Rol.
     */
    private volatile Rol rol;

    /**
     * Cambio clave.
     */
    private volatile boolean cambioClave;

    /**
     *  Ejecuta la operacion de iniciar.
     *  @param valorUsuario Valor usuario
     *  @param valorRol Valor rol
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void iniciar(final String valorUsuario, final Rol valorRol) {
        this.cambioClave = false;
        this.usuario = valorUsuario;
        this.rol = valorRol;
    }

    /**
     *  Ejecuta la operacion de cerrar.
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void cerrar() {
        cambioClave = false;
        usuario = null;
        rol = null;
    }

    /**
     *  Ejecuta la operacion de usuario.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String usuario() {
        return usuario;
    }

    /**
     *  Ejecuta la operacion de rol.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Rol rol() {
        return rol;
    }

    /**
     *  Ejecuta la operacion de requiere cambio clave.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public boolean requiereCambioClave() {
        return cambioClave;
    }

    /**
     *  Ejecuta la operacion de requerir cambio clave.
     *  @param valor Valor
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void requerirCambioClave(final boolean valor) {
        cambioClave = valor;
    }

    /**
     *  Ejecuta la operacion de exigir autenticado.
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void exigirAutenticado() {
        if (rol == null) {
            throw new ReglaNegocioException("Inicie sesion.");
        }
    }

    /**
     *  Ejecuta la operacion de exigir.
     *  @param permitidos Permitidos
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void exigir(final Rol... permitidos) {
        if (cambioClave) {
            throw new ReglaNegocioException("Debe cambiar su clave inicial "
                    + "antes de continuar.");
        }
        if (rol != null && Arrays.asList(permitidos).contains(rol)) {
            return;
        }
        throw new ReglaNegocioException("Su rol no permite esta operacion.");
    }

    /**
     *  Ejecuta la operacion de exigir clinico.
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void exigirClinico() {
        exigir(Rol.ADMINISTRADOR, Rol.VETERINARIO);
    }

    /**
     *  Ejecuta la operacion de exigir recepcion.
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void exigirRecepcion() {
        exigir(Rol.ADMINISTRADOR, Rol.RECEPCION);
    }
}

