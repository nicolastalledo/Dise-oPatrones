package com.vetcuida.repository.impl;

import com.vetcuida.model.ConsultaVeterinaria;
import com.vetcuida.repository.ConsultaRepository;
import com.vetcuida.repository.ConsultasRegistro;
import com.vetcuida.repository.DatosRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de consulta repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class ConsultaRepositoryJdbc implements ConsultaRepository {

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
     *  Persiste consulta veterinaria2.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarConsultaVeterinaria2(final ConsultaVeterinaria r) {
        long id = datos.insertar("INSERT INTO "
                + "consulta_veterinaria(mascota_i" + "d,veterina"
                + "rio_id,fecha,motivo,diagnostic" + "o,indicaci"
                + "ones) VALUES(?,?,?,?,?,?)", r.getMascotaId(), r
                .getVeterinarioId(), r.getFecha(), r.getMotivo(), r
                .getDiagnostico(), r.getIndicaciones());
        r.setId(id);
        return id;
    }
}

