package com.vetcuida.repository.impl;

import com.vetcuida.model.Desparasitacion;
import com.vetcuida.repository.ConsultasRegistro;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.DesparasitacionRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de desparasitacion repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class DesparasitacionRepositoryJdbc implements
        DesparasitacionRepository {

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
        return datos.consultar(ConsultasRegistro.porId(tabla, false), id);
    }

    /**
     *  Persiste desparasitacion2.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarDesparasitacion2(final Desparasitacion r) {
        long id = datos.insertar("INSERT INTO "
                + "desparasitacion(mascota_id,vet" + "erinario_i"
                + "d,producto,aplicacion,proxima_" + "dosis) "
                + "VALUES(?,?,?,?,?)", r.getMascotaId(), r.getVeterinarioId(), r
                .getProducto(), r.getAplicacion(), r.getProximaDosis());
        r.setId(id);
        return id;
    }
}

