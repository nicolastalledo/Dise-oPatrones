package com.vetcuida.repository.impl;

import com.vetcuida.model.CorreccionClinica;
import com.vetcuida.repository.ConsultasRegistro;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.NotasClinicasRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de notas clinicas repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class NotasClinicasRepositoryJdbc implements
        NotasClinicasRepository {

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
     *  Persiste correccion clinica2.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarCorreccionClinica2(final CorreccionClinica r) {
        long id = datos.insertar("INSERT INTO "
                + "correccion_clinica(consulta_id" + ",usuario,f"
                + "echa,motivo,nota) VALUES(?,?,?,?,?)", r.getConsultaId(), r
                .getUsuario(), r.getFecha(), r.getMotivo(), r.getNota());
        r.setId(id);
        return id;
    }
}

