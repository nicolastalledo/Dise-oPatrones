package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.Diagnostico;
import com.vetcuida.model.Recordatorio;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.SeguimientoRepository;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.SeguimientoPacienteService;
import com.vetcuida.validation.Validaciones;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Componente de seguimiento paciente service impl.
 */
@Service
@RequiredArgsConstructor
public final class SeguimientoPacienteServiceImpl implements
        SeguimientoPacienteService {

    /**
     * Valor de longitud maxima 500.
     */
    private static final int LONGITUD_MAXIMA_500 = 500;

    /**
     * Valor de longitud maxima 30.
     */
    private static final int LONGITUD_MAXIMA_30 = 30;

    /**
     * Valor de longitud maxima 2000.
     */
    private static final int LONGITUD_MAXIMA_2000 = 2000;

    /**
     * Puerto de persistencia del modulo.
     */
    private final SeguimientoRepository repositorio;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Publicador de cambios para actualizar las vistas.
     */
    private final PublicadorEventos eventos;

    /**
     *  Ejecuta la operacion de diagnostico.
     *  @param consulta Consulta
     *  @param descripcion Descripcion
     *  @param codigo Codigo
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long diagnostico(final long consulta, final String descripcion,
            final String codigo) {
        sesion.exigirClinico();
        if (!repositorio.consultaExiste(consulta)) {
            throw new ReglaNegocioException("Consulta inexistente.");
        }
        var d = new Diagnostico();
        d.setConsultaId(consulta);
        d.setDescripcion(Validaciones.texto(descripcion, "Descripcion",
                LONGITUD_MAXIMA_2000, true));
        d.setCodigo(Validaciones.texto(codigo, "Codigo", LONGITUD_MAXIMA_30,
                false));
        long id = repositorio.guardar(d);
        eventos.publicar();
        return id;
    }

    /**
     *  Ejecuta la operacion de recordatorio.
     *  @param mascota Mascota
     *  @param descripcion Descripcion
     *  @param fecha Fecha
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long recordatorio(final long mascota, final String descripcion,
            final LocalDate fecha) {
        sesion.exigirClinico();
        if (!repositorio.mascotaExiste(mascota)) {
            throw new ReglaNegocioException("Mascota inexistente.");
        }
        if (fecha == null) {
            throw new ReglaNegocioException("Indique la fecha de seguimiento.");
        }
        var r = new Recordatorio();
        r.setMascotaId(mascota);
        r.setDescripcion(Validaciones.texto(descripcion, "Descripcion",
                LONGITUD_MAXIMA_500, true));
        r.setFecha(fecha);
        r.setAtendido(false);
        long id = repositorio.guardar(r);
        eventos.publicar();
        return id;
    }

    /**
     *  Ejecuta la operacion de diagnosticos.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Diagnostico> diagnosticos() {
        sesion.exigirClinico();
        return repositorio.diagnosticos();
    }

    /**
     *  Ejecuta la operacion de recordatorios.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Recordatorio> recordatorios() {
        sesion.exigirClinico();
        return repositorio.recordatorios();
    }

    /**
     *  Ejecuta la operacion de atender.
     *  @param id Identificador persistente del registro
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void atender(final long id) {
        sesion.exigirClinico();
        if (repositorio.atender(id) != 1) {
            throw new ReglaNegocioException("El seguimiento no existe o ya "
                    + "esta atendido.");
        }
        eventos.publicar();
    }
}

