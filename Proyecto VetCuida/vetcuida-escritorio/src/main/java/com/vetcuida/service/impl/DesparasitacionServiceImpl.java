package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.Desparasitacion;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.DesparasitacionRepository;
import com.vetcuida.repository.impl.DesparasitacionRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.DesparasitacionService;
import com.vetcuida.validation.Validaciones;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de desparasitacion service impl.
 */
@Service
public final class DesparasitacionServiceImpl implements
        DesparasitacionService {

    /**
     * Valor de longitud maxima 100.
     */
    private static final int LONGITUD_MAXIMA_100 = 100;

    /**
     * Puerto de persistencia del modulo.
     */
    private final DesparasitacionRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public DesparasitacionServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos, final
            DesparasitacionRepository valorRepositorio) {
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
    public DesparasitacionServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                DesparasitacionRepositoryJdbc(valorDatos));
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
     *  Ejecuta la operacion de desparasitar.
     *  @param mascota Mascota
     *  @param veterinario Veterinario
     *  @param producto Producto
     *  @param aplicacion Aplicacion
     *  @param proxima Proxima
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long desparasitar(final long mascota, final long veterinario, final
            String producto, final LocalDate aplicacion, final LocalDate
            proxima) {
        sesion.exigirClinico();
        existe("mascota", mascota);
        existe("veterinario", veterinario);
        String p = texto(producto, LONGITUD_MAXIMA_100);
        if (aplicacion == null || aplicacion.isAfter(LocalDate.now())
                || (proxima != null && !proxima.isAfter(aplicacion))) {
            throw new ReglaNegocioException("Revise las fechas de "
                    + "desparasitacion.");
        }
        long id = repositorio.guardarDesparasitacion2(Desparasitacion
                .paraRegistro1(((Number) (Object) (mascota)).longValue(),
                ((Number) (Object) (veterinario)).longValue(), p, aplicacion,
                proxima));
        eventos.publicar();
        return id;
    }
}

