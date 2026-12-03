package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.RegistroVacunacion;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.VacunacionRepository;
import com.vetcuida.repository.impl.VacunacionRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.VacunacionService;
import com.vetcuida.validation.Validaciones;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de vacunacion service impl.
 */
@Service
public final class VacunacionServiceImpl implements VacunacionService {

    /**
     * Valor de longitud maxima 100.
     */
    private static final int LONGITUD_MAXIMA_100 = 100;

    /**
     * Puerto de persistencia del modulo.
     */
    private final VacunacionRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public VacunacionServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos, final
            VacunacionRepository valorRepositorio) {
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
    public VacunacionServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                VacunacionRepositoryJdbc(valorDatos));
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
     *  Ejecuta la operacion de vacunacion.
     *  @param mascota Mascota
     *  @param vacuna Vacuna
     *  @param veterinario Veterinario
     *  @param fecha Fecha
     *  @param proxima Proxima
     *  @param loteEntrada Lote entrada
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void vacunacion(final long mascota, final long vacuna, final long
            veterinario, final LocalDate fecha, final LocalDate proxima, final
            String loteEntrada) {
        String lote = loteEntrada;
        sesion.exigirClinico();
        existe("mascota", mascota);
        existe("vacuna", vacuna);
        existe("veterinario", veterinario);
        if (fecha == null || fecha.isAfter(LocalDate.now()) || proxima == null
                || !proxima.isAfter(fecha)) {
            throw new ReglaNegocioException("Revise las fechas de "
                    + "aplicacion y proxima dosis.");
        }
        var especieMascota = repositorio.buscarMascota2(mascota).get(0)
                .get("especie");
        var especieVacuna = repositorio.buscarVacuna3(vacuna).get(0)
                .get("especie");
        if (especieVacuna != null && !especieVacuna.equals("OTRO")
                && !especieVacuna.equals(especieMascota)) {
            throw new ReglaNegocioException("La vacuna seleccionada no "
                    + "corresponde a la especie " + "registrada.");
        }
        lote = requerido(lote, "Lote", LONGITUD_MAXIMA_100);
        repositorio.guardarRegistroVacunacion4(RegistroVacunacion
                .paraRegistro1(((Number) (Object) (mascota)).longValue(),
                ((Number) (Object) (vacuna)).longValue(), ((Number) (Object)
                (veterinario)).longValue(), fecha, proxima, lote));
        eventos.publicar();
    }
}

