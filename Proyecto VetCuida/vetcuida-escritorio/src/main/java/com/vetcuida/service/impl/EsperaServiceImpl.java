package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.SolicitudEspera;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.EsperaRepository;
import com.vetcuida.repository.impl.EsperaRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.EsperaService;
import com.vetcuida.validation.Validaciones;
import java.time.LocalDateTime;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de espera service impl.
 */
@Service
public final class EsperaServiceImpl implements EsperaService {

    /**
     * Valor de longitud maxima 500.
     */
    private static final int LONGITUD_MAXIMA_500 = 500;

    /**
     * Puerto de persistencia del modulo.
     */
    private final EsperaRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public EsperaServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos, final
            EsperaRepository valorRepositorio) {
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
    public EsperaServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                EsperaRepositoryJdbc(valorDatos));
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
     *  Ejecuta la operacion de agregar espera.
     *  @param mascota Mascota
     *  @param urgente Urgente
     *  @param motivo Motivo
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long agregarEspera(final long mascota, final boolean urgente, final
            String motivo) {
        sesion.exigirRecepcion();
        registro("mascota", mascota);
        String texto = requerido(motivo, LONGITUD_MAXIMA_500);
        long id = datos.enTransaccion(d -> {
            repositorio.buscarMascota2(mascota);
            if (!repositorio.buscarSolicitudEspera3(mascota).isEmpty()) {
                throw new
                        ReglaNegocioException("La mascota ya esta en espera.");
            }
            return repositorio.guardarSolicitudEspera4(SolicitudEspera
                    .paraRegistro1(((Number) (Object) (mascota)).longValue(),
                    LocalDateTime.now(), urgente, 0, texto, "PENDIENTE"));
        });
        eventos.publicar();
        return id;
    }

    /**
     *  Ejecuta la operacion de cerrar espera.
     *  @param id Identificador persistente del registro
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void cerrarEspera(final long id) {
        sesion.exigirRecepcion();
        if (repositorio.actualizarSolicitudEspera5(id) != 1) {
            throw new ReglaNegocioException("La solicitud ya fue atendida.");
        }
        eventos.publicar();
    }
}

