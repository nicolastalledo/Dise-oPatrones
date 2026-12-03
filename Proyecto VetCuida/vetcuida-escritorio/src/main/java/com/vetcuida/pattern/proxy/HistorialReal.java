package com.vetcuida.pattern.proxy;

import com.vetcuida.repository.DatosRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Componente de historial real.
 */
@Component
@RequiredArgsConstructor
public final class HistorialReal implements HistorialClinico {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     *  Ejecuta la operacion de consultar.
     *  @param mascotaId Mascota id
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> consultar(final long mascotaId) {
        var consultas = datos.consultar("SELECT c.id,c.fecha,c.motivo,c"
                + ".diagnosti" + "co,c.indicaciones,v.nombres AS "
                + "veterinario FROM " + "consulta_veterinaria c "
                + "JOIN veterinario v ON " + "v.id=c.veterinario_id WHERE "
                + "c.mascota_id=? ORDER BY " + "c.fecha DESC", mascotaId);
        for (var c : consultas) {
            c.put("notas_aclaratorias", datos
                    .consultar("SELECT fecha,usuario,motivo,no"
                    + "ta FROM correccion_clinica "
                    + "WHERE consulta_id=? ORDER BY " + "id", c.get("id")));
        }
        return consultas;
    }
}

