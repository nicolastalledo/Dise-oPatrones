package com.vetcuida.service.impl;

import com.vetcuida.model.Rol;
import com.vetcuida.repository.CatalogoLecturas;
import com.vetcuida.repository.LecturaModulo;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.ConsultaDatos;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Componente de consulta datos impl.
 */
@Service
public final class ConsultaDatosImpl implements ConsultaDatos {

    /**
     * Catalogo.
     */
    private final CatalogoLecturas catalogo;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Modulos.
     */
    private final Map<String, LecturaModulo> modulos;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorCatalogo Valor catalogo
     * @param valorSesion Valor sesion
     */
    public ConsultaDatosImpl(final CatalogoLecturas valorCatalogo, final
            Sesion valorSesion) {
        this.catalogo = valorCatalogo;
        this.sesion = valorSesion;
        Map<String, LecturaModulo> m = new LinkedHashMap<>();
        for (var lectura : valorCatalogo.modulos()) {
            if (m.put(lectura.nombre(), lectura) != null) {
                throw new IllegalArgumentException("Modulo duplicado");
            }
        }
        modulos = Map.copyOf(m);
    }

    /**
     *  Ejecuta la operacion de resumen.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Map<String, Object> resumen() {
        return catalogo.resumen();
    }

    /**
     *  Ejecuta la operacion de listar.
     *  @param nombre Nombre utilizado para identificar el registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> listar(final String nombre) {
        LecturaModulo modulo = modulos.get(nombre);
        if (modulo == null) {
            throw new IllegalArgumentException("Modulo desconocido");
        }
        sesion.exigir(modulo.roles().toArray(Rol[]::new));
        return modulo.leer();
    }
}

