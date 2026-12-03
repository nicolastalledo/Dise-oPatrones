package com.vetcuida.repository.impl;

import com.vetcuida.model.RegistroVacunacion;
import com.vetcuida.repository.ConsultasRegistro;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.VacunacionRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de vacunacion repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class VacunacionRepositoryJdbc implements VacunacionRepository {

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
     *  Consulta mascota2.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarMascota2(final Object...
            parametros) {
        return datos.consultar("SELECT especie FROM mascota " + "WHERE id=?",
                parametros);
    }

    /**
     *  Consulta vacuna3.
     *  @param parametros Parametros
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> buscarVacuna3(final Object... parametros) {
        return datos.consultar("SELECT especie FROM vacuna " + "WHERE id=?",
                parametros);
    }

    /**
     *  Persiste registro vacunacion4.
     *  @param r R
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarRegistroVacunacion4(final RegistroVacunacion r) {
        long id = datos.insertar("INSERT INTO "
                + "registro_vacunacion(mascota_id" + ",vacuna_id"
                + ",veterinario_id,aplicacion,pro" + "xima_dosis"
                + ",lote) VALUES(?,?,?,?,?,?)", r.getMascotaId(), r
                .getVacunaId(), r.getVeterinarioId(), r.getAplicacion(), r
                .getProximaDosis(), r.getLote());
        r.setId(id);
        return id;
    }
}

