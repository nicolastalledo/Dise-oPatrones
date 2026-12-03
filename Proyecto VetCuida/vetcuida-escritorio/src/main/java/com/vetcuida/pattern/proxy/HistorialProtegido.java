package com.vetcuida.pattern.proxy;

import com.vetcuida.model.Rol;
import com.vetcuida.security.Sesion;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Componente de historial protegido.
 */
@Component
@Primary
public final class HistorialProtegido implements HistorialClinico {

    /**
     * Real.
     */
    private final HistorialClinico real;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorReal Valor real
     * @param valorSesion Valor sesion
     */
    public HistorialProtegido(@Qualifier("historialReal") final
            HistorialClinico valorReal, final Sesion valorSesion) {
        this.real = valorReal;
        this.sesion = valorSesion;
    }

    /**
     *  Ejecuta la operacion de consultar.
     *  @param mascota Mascota
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> consultar(final long mascota) {
        sesion.exigir(Rol.ADMINISTRADOR, Rol.VETERINARIO);
        return real.consultar(mascota);
    }
}

