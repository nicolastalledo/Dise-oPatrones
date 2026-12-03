package com.vetcuida.repository.impl;

import com.vetcuida.model.SignoVital;
import com.vetcuida.repository.ConsultasRegistro;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.SignosRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de signos repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class SignosRepositoryJdbc implements SignosRepository {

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
     *  Persiste signo vital2.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarSignoVital2(final SignoVital r) {
        long id = datos.insertar("INSERT INTO "
                + "signo_vital(consulta_id,peso,t" + "emperatura"
                + ",frecuencia_cardiaca) " + "VALUES(?,?,?,?)", r
                .getConsultaId(), r.getPeso(), r.getTemperatura(), r
                .getFrecuenciaCardiaca());
        r.setId(id);
        return id;
    }
}

