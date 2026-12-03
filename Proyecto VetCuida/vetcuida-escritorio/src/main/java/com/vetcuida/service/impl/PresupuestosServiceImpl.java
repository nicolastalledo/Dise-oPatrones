package com.vetcuida.service.impl;

import com.vetcuida.dto.Cotizacion;
import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.DetallePresupuesto;
import com.vetcuida.model.Presupuesto;
import com.vetcuida.pattern.decorator.ConAnalisis;
import com.vetcuida.pattern.decorator.ConCuracion;
import com.vetcuida.pattern.decorator.ConsultaBase;
import com.vetcuida.pattern.decorator.Prestacion;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.pattern.singleton.ConfiguracionVetCuida;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.PresupuestosRepository;
import com.vetcuida.repository.impl.PresupuestosRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.PresupuestosService;
import com.vetcuida.validation.Validaciones;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de presupuestos service impl.
 */
@Service
public final class PresupuestosServiceImpl implements PresupuestosService {

    /**
     * Valor de longitud maxima 500.
     */
    private static final int LONGITUD_MAXIMA_500 = 500;

    /**
     * Puerto de persistencia del modulo.
     */
    private final PresupuestosRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public PresupuestosServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos, final
            PresupuestosRepository valorRepositorio) {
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
    public PresupuestosServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                PresupuestosRepositoryJdbc(valorDatos));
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
     * Ejecuta la operacion de texto.
     * @param s S
     * @param max Max
     * @return resultado de la operacion
     */
    private String texto(final String s, final int max) {
        return requerido(s, max);
    }

    /**
     * Ejecuta la operacion de existe.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     */
    private void existe(final String tabla, final long id) {
        registro(tabla, id);
    }

    /**
     *  Ejecuta la operacion de cotizar.
     *  @param mascota Mascota
     *  @param analisis Analisis
     *  @param curacion Curacion
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Cotizacion cotizar(final long mascota, final boolean analisis,
            final boolean curacion) {
        sesion.exigirRecepcion();
        var m = registro("mascota", mascota);
        Prestacion p = new ConsultaBase();
        if (analisis) {
            p = new ConAnalisis(p);
        }
        if (curacion) {
            p = new ConCuracion(p);
        }
        var filas = repositorio.buscarMembresia2(m.get("propietario_id"));
        BigDecimal descuento = filas.isEmpty() ? BigDecimal.ZERO
                : new
                BigDecimal(filas.get(0).get("descuento").toString());
        BigDecimal total = p.precio().multiply(BigDecimal.ONE
                .subtract(descuento.movePointLeft(2))).setScale(2,
                RoundingMode.HALF_UP);
        return new Cotizacion(p.descripcion(), p.precio(), descuento, total);
    }

    /**
     *  Persiste presupuesto.
     *  @param mascota Mascota
     *  @param analisis Analisis
     *  @param curacion Curacion
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardarPresupuesto(final long mascota, final boolean analisis,
            final boolean curacion) {
        sesion.exigirRecepcion();
        long id = datos.enTransaccion(d -> {
            var m = registro("mascota", mascota);
            var c = cotizar(mascota, analisis, curacion);
            long presupuesto = repositorio.guardarPresupuesto3(Presupuesto
                    .paraRegistro1(((Number) (Object) (m
                    .get("propietario_id"))).longValue(), ((Number) (Object)
                    (mascota)).longValue(), LocalDate.now(), c.total(), c
                    .descripcion(), c.subtotal(), c.descuento()));
            detalle(d, presupuesto, "Consulta general", ConfiguracionVetCuida
                    .getInstance().precioConsulta());
            if (analisis) {
                detalle(d, presupuesto, "Analisis de laboratorio",
                        ConfiguracionVetCuida.getInstance().precioAnalisis());
            }
            if (curacion) {
                detalle(d, presupuesto, "Curacion", ConfiguracionVetCuida
                        .getInstance().precioCuracion());
            }
            return presupuesto;
        });
        eventos.publicar();
        return id;
    }

    /**
     * Ejecuta la operacion de detalle.
     * @param d D
     * @param presupuesto Presupuesto
     * @param nombre Nombre utilizado para identificar el registro
     * @param precio Precio
     */
    private void detalle(final DatosRepository d, final long presupuesto,
            final String nombre, final BigDecimal precio) {
        var servicio = repositorio.servicioActivo(nombre).orElseThrow(() ->
                new ReglaNegocioException("Falta el servicio " + nombre));
        repositorio.guardarDetallePresupuesto5(DetallePresupuesto
                .paraRegistro1(((Number) (Object) (presupuesto)).longValue(),
                servicio.getId(), 1, precio));
    }

    /**
     *  Ejecuta la operacion de anular presupuesto.
     *  @param id Identificador persistente del registro
     *  @param motivo Motivo
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void anularPresupuesto(final long id, final String motivo) {
        sesion.exigirRecepcion();
        String m = texto(motivo, LONGITUD_MAXIMA_500);
        if (repositorio.actualizarPresupuesto6(m, id) != 1) {
            throw new ReglaNegocioException("El presupuesto no existe o ya "
                    + "esta anulado.");
        }
        eventos.publicar();
    }

    /**
     *  Ejecuta la operacion de detalle presupuesto.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> detallePresupuesto(final long id) {
        sesion.exigirRecepcion();
        existe("presupuesto", id);
        return repositorio.buscarDetallePresupuesto7(id);
    }
}

