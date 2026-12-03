package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.Tratamiento;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.TratamientosRepository;
import com.vetcuida.repository.impl.TratamientosRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.TratamientosService;
import com.vetcuida.validation.Validaciones;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de tratamientos service impl.
 */
@Service
public final class TratamientosServiceImpl implements TratamientosService {

    /**
     * Valor de longitud maxima 2000.
     */
    private static final int LONGITUD_MAXIMA_2000 = 2000;

    /**
     * Puerto de persistencia del modulo.
     */
    private final TratamientosRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public TratamientosServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos, final
            TratamientosRepository valorRepositorio) {
        this.datos = valorDatos;
        this.sesion = valorSesion;
        this.eventos = valorEventos;
        this.repositorio = valorRepositorio;
    }

    /**
     * Constructor compatible para pruebas de integracion existentes.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     */
    public TratamientosServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                TratamientosRepositoryJdbc(valorDatos));
    }

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Publicador de cambios para actualizar las vistas.
     */
    private final PublicadorEventos eventos;

    /**
     * Ejecuta la operacion de requerido.
     * @param s S
     * @param max Max
     * @return resultado de la operacion
     */
    private String requerido(final String s, final int max) {
        return Validaciones.requerido(s, "Campo", max);
    }

    /**
     * Ejecuta la operacion de registro.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    private Map<String, Object> registro(final String tabla, final long id) {
        var f = repositorio.buscarRegistro1(tabla, id);
        if (f.isEmpty()) {
            throw new ReglaNegocioException("Registro inexistente.");
        }
        return f.get(0);
    }

    /**
     *  Ejecuta la operacion de tratamiento.
     *  @param consulta Consulta
     *  @param descripcion Descripcion
     *  @param inicio Inicio
     *  @param fin Fin
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long tratamiento(final long consulta, final String descripcion,
            final LocalDate inicio, final LocalDate fin) {
        sesion.exigirClinico();
        registro("consulta_veterinaria", consulta);
        String texto = requerido(descripcion, LONGITUD_MAXIMA_2000);
        if (inicio == null || fin == null || fin.isBefore(inicio)) {
            throw new
                    ReglaNegocioException("Revise el periodo del tratamiento.");
        }
        long id = repositorio.guardarTratamiento2(Tratamiento
                .paraRegistro1(((Number) (Object) (consulta)).longValue(),
                texto, inicio, fin));
        eventos.publicar();
        return id;
    }
}

