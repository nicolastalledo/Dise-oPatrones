package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.PlanMembresia;
import com.vetcuida.model.Rol;
import com.vetcuida.model.Vacuna;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.CatalogosRepository;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.impl.CatalogosRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.CatalogosService;
import com.vetcuida.validation.Validaciones;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de catalogos service impl.
 */
@Service
public final class CatalogosServiceImpl implements CatalogosService {

    /**
     * Valor de limite editar plan 100.
     */
    private static final int LIMITE_EDITAR_PLAN_100 = 100;

    /**
     * Valor de limite plan 100.
     */
    private static final int LIMITE_PLAN_100 = 100;

    /**
     * Valor de longitud maxima 50.
     */
    private static final int LONGITUD_MAXIMA_50 = 50;

    /**
     * Valor de longitud maxima 100.
     */
    private static final int LONGITUD_MAXIMA_100 = 100;

    /**
     * Puerto de persistencia del modulo.
     */
    private final CatalogosRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public CatalogosServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos, final
            CatalogosRepository valorRepositorio) {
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
    public CatalogosServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                CatalogosRepositoryJdbc(valorDatos));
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
     * Ejecuta la operacion de admin.
     */
    private void admin() {
        sesion.exigir(Rol.ADMINISTRADOR);
    }

    /**
     * Ejecuta la operacion de nombre.
     * @param s S
     * @param max Max
     * @return resultado de la operacion
     */
    private String nombre(final String s, final int max) {
        return Validaciones.requerido(s, "Campo", max);
    }

    /**
     *  Ejecuta la operacion de vacuna.
     *  @param nombre Nombre utilizado para identificar el registro
     *  @param especie Especie
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long vacuna(final String nombre, final String especie) {
        admin();
        String n = nombre(nombre, LONGITUD_MAXIMA_100);
        if (!Set.of("PERRO", "GATO", "OTRO").contains(especie)) {
            throw new ReglaNegocioException("Especie invalida.");
        }
        long id = repositorio.guardarVacuna1(Vacuna.paraRegistro1(n, especie));
        eventos.publicar();
        return id;
    }

    /**
     *  Ejecuta la operacion de plan.
     *  @param nombre Nombre utilizado para identificar el registro
     *  @param descuento Descuento
     *  @param prioridad Prioridad
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long plan(final String nombre, final BigDecimal descuento, final
            int prioridad) {
        admin();
        String n = nombre(nombre, LONGITUD_MAXIMA_50);
        if (descuento == null || descuento.signum() < 0 || descuento
                .compareTo(new BigDecimal("100")) > 0 || descuento.scale() > 2
                || prioridad < 0 || prioridad > LIMITE_PLAN_100) {
            throw new ReglaNegocioException("Descuento entre 0 y 100 con "
                    + "dos decimales; prioridad entre " + "0 y 100.");
        }
        if (!repositorio.buscarPlanMembresia2(n).isEmpty()) {
            throw new ReglaNegocioException("Ya existe ese plan.");
        }
        long id = repositorio.guardarPlanMembresia3(PlanMembresia
                .paraRegistro1(n, descuento, prioridad));
        eventos.publicar();
        return id;
    }

    /**
     *  Ejecuta la operacion de catalogo.
     *  @param tipo Tipo
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> catalogo(final String tipo) {
        admin();
        return switch (tipo) {
            case "Vacunas" ->
                repositorio.buscarVacuna4();
            case "Planes" ->
                repositorio.buscarPlanMembresia5();
            default ->
                throw new IllegalArgumentException("Catalogo desconocido");
        };
    }

    /**
     *  Ejecuta la operacion de editar vacuna.
     *  @param id Identificador persistente del registro
     *  @param nombre Nombre utilizado para identificar el registro
     *  @param especie Especie
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void editarVacuna(final long id, final String nombre, final String
            especie) {
        admin();
        String n = nombre(nombre, LONGITUD_MAXIMA_100);
        if (!Set.of("PERRO", "GATO", "OTRO").contains(especie)) {
            throw new ReglaNegocioException("Especie invalida.");
        }
        if (repositorio.actualizarVacuna6(n, especie, id) != 1) {
            throw new ReglaNegocioException("Vacuna inexistente.");
        }
        eventos.publicar();
    }

    /**
     *  Ejecuta la operacion de editar plan.
     *  @param id Identificador persistente del registro
     *  @param nombre Nombre utilizado para identificar el registro
     *  @param descuento Descuento
     *  @param prioridad Prioridad
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void editarPlan(final long id, final String nombre, final
            BigDecimal descuento, final int prioridad) {
        admin();
        String n = nombre(nombre, LONGITUD_MAXIMA_50);
        if (descuento == null || descuento.signum() < 0 || descuento
                .compareTo(new BigDecimal("100")) > 0 || descuento.scale() > 2
                || prioridad < 0 || prioridad > LIMITE_EDITAR_PLAN_100) {
            throw new ReglaNegocioException("Revise descuento y prioridad.");
        }
        if (!repositorio.buscarPlanMembresia7(n, id).isEmpty()) {
            throw new ReglaNegocioException("Nombre de plan duplicado.");
        }
        if (repositorio.actualizarPlanMembresia8(n, descuento, prioridad, id)
                != 1) {
            throw new ReglaNegocioException("Plan inexistente.");
        }
        eventos.publicar();
    }
}

