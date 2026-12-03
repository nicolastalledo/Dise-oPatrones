package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.ConsultaVeterinaria;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.ConsultaRepository;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.impl.ConsultaRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.ConsultaService;
import com.vetcuida.validation.Validaciones;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de consulta service impl.
 */
@Service
public final class ConsultaServiceImpl implements ConsultaService {

    /**
     * Valor de longitud maxima 3000.
     */
    private static final int LONGITUD_MAXIMA_3000 = 3000;

    /**
     * Valor de longitud maxima 2000.
     */
    private static final int LONGITUD_MAXIMA_2000 = 2000;

    /**
     * Valor de longitud maxima 500.
     */
    private static final int LONGITUD_MAXIMA_500 = 500;

    /**
     * Puerto de persistencia del modulo.
     */
    private final ConsultaRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public ConsultaServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos, final
            ConsultaRepository valorRepositorio) {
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
    public ConsultaServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                ConsultaRepositoryJdbc(valorDatos));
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
     * @param nombre Nombre utilizado para identificar el registro
     * @param max Max
     * @return resultado de la operacion
     */
    private String requerido(final String s, final String nombre, final int
            max) {
        return Validaciones.requerido(s, nombre, max);
    }

    /**
     * Ejecuta la operacion de existe.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     */
    private void existe(final String tabla, final long id) {
        if (repositorio.buscarRegistro1(tabla, id).isEmpty()) {
            throw new
                    ReglaNegocioException(
                            "No existe el registro seleccionado.");
        }
    }

    /**
     *  Ejecuta la operacion de consulta.
     *  @param mascota Mascota
     *  @param veterinario Veterinario
     *  @param motivoEntrada Motivo entrada
     *  @param diagnosticoEntrada Diagnostico entrada
     *  @param indicacionesEntrada Indicaciones entrada
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void consulta(final long mascota, final long veterinario, final
            String motivoEntrada, final String diagnosticoEntrada, final
            String indicacionesEntrada) {
        String indicaciones = indicacionesEntrada;
        String diagnostico = diagnosticoEntrada;
        String motivo = motivoEntrada;
        sesion.exigirClinico();
        existe("mascota", mascota);
        existe("veterinario", veterinario);
        motivo = requerido(motivo, "Motivo", LONGITUD_MAXIMA_500);
        diagnostico = requerido(diagnostico, "Diagnostico",
                LONGITUD_MAXIMA_2000);
        indicaciones = requerido(indicaciones, "Indicaciones",
                LONGITUD_MAXIMA_3000);
        repositorio.guardarConsultaVeterinaria2(ConsultaVeterinaria
                .paraRegistro2(((Number) (Object) (mascota)).longValue(),
                ((Number) (Object) (veterinario)).longValue(), LocalDateTime
                .now(), motivo, diagnostico, indicaciones));
        eventos.publicar();
    }
}

