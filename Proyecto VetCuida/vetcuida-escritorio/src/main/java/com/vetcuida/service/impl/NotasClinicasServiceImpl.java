package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.CorreccionClinica;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.NotasClinicasRepository;
import com.vetcuida.repository.impl.NotasClinicasRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.NotasClinicasService;
import com.vetcuida.validation.Validaciones;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de notas clinicas service impl.
 */
@Service
public final class NotasClinicasServiceImpl implements NotasClinicasService {

    /**
     * Valor de longitud maxima 3000.
     */
    private static final int LONGITUD_MAXIMA_3000 = 3000;

    /**
     * Valor de longitud maxima 500.
     */
    private static final int LONGITUD_MAXIMA_500 = 500;

    /**
     * Puerto de persistencia del modulo.
     */
    private final NotasClinicasRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public NotasClinicasServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos, final
            NotasClinicasRepository valorRepositorio) {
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
    public NotasClinicasServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                NotasClinicasRepositoryJdbc(valorDatos));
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
     * Ejecuta la operacion de texto.
     * @param s S
     * @param max Max
     * @return resultado de la operacion
     */
    private String texto(final String s, final int max) {
        return Validaciones.requerido(s, "Campo", max);
    }

    /**
     * Ejecuta la operacion de existe.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     */
    private void existe(final String tabla, final long id) {
        if (repositorio.buscarRegistro1(tabla, id).isEmpty()) {
            throw new ReglaNegocioException("Registro inexistente.");
        }
    }

    /**
     *  Ejecuta la operacion de corregir.
     *  @param consulta Consulta
     *  @param motivo Motivo
     *  @param nota Nota
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long corregir(final long consulta, final String motivo, final
            String nota) {
        sesion.exigirClinico();
        existe("consulta_veterinaria", consulta);
        String m = texto(motivo, LONGITUD_MAXIMA_500);
        String n = texto(nota, LONGITUD_MAXIMA_3000);
        long id = repositorio.guardarCorreccionClinica2(CorreccionClinica
                .paraRegistro1(((Number) (Object) (consulta)).longValue(),
                sesion.usuario(), LocalDateTime.now(), m, n));
        eventos.publicar();
        return id;
    }
}

