package com.vetcuida.repository.impl;

import com.vetcuida.model.Tratamiento;
import com.vetcuida.repository.ConsultasRegistro;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.TratamientosRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de tratamientos repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class TratamientosRepositoryJdbc implements
        TratamientosRepository {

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
        return datos.consultar(ConsultasRegistro.porId(tabla, true), id);
    }

    /**
     *  Persiste tratamiento2.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarTratamiento2(final Tratamiento r) {
        long id = datos.insertar("INSERT INTO "
                + "tratamiento(consulta_id,descri" + "pcion,inic"
                + "io,fin) VALUES(?,?,?,?)", r.getConsultaId(), r
                .getDescripcion(), r.getInicio(), r.getFin());
        r.setId(id);
        return id;
    }
}

