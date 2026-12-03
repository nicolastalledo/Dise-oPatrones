package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.Especialidad;
import com.vetcuida.model.Rol;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.ProfesionalesRepository;
import com.vetcuida.repository.impl.ProfesionalesRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.ProfesionalesService;
import com.vetcuida.validation.Validaciones;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de profesionales service impl.
 */
@Service
public final class ProfesionalesServiceImpl implements ProfesionalesService {

    /**
     * Valor de longitud maxima 30.
     */
    private static final int LONGITUD_MAXIMA_30 = 30;

    /**
     * Valor de longitud maxima 150.
     */
    private static final int LONGITUD_MAXIMA_150 = 150;

    /**
     * Valor de longitud maxima 300.
     */
    private static final int LONGITUD_MAXIMA_300 = 300;

    /**
     * Valor de longitud maxima 100.
     */
    private static final int LONGITUD_MAXIMA_100 = 100;

    /**
     * Puerto de persistencia del modulo.
     */
    private final ProfesionalesRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public ProfesionalesServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos, final
            ProfesionalesRepository valorRepositorio) {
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
    public ProfesionalesServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                ProfesionalesRepositoryJdbc(valorDatos));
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
     *  Ejecuta la operacion de veterinarios.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> veterinarios() {
        sesion.exigir(Rol.ADMINISTRADOR);
        return repositorio.buscarVeterinario1();
    }

    /**
     *  Ejecuta la operacion de especialidades.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> especialidades() {
        sesion.exigir(Rol.ADMINISTRADOR);
        return repositorio.buscarEspecialidad2();
    }

    /**
     *  Ejecuta la operacion de especialidad.
     *  @param nombre Nombre utilizado para identificar el registro
     *  @param descripcion Descripcion
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long especialidad(final String nombre, final String descripcion) {
        sesion.exigir(Rol.ADMINISTRADOR);
        String n = Validaciones.requerido(nombre, "Nombre",
                LONGITUD_MAXIMA_100);
        String d = Validaciones.texto(descripcion, "Descripcion",
                LONGITUD_MAXIMA_300, false);
        if (!repositorio.buscarEspecialidad3(n).isEmpty()) {
            throw new ReglaNegocioException("La especialidad ya existe.");
        }
        long id = repositorio.guardarEspecialidad4(Especialidad
                .paraRegistro1(n, d));
        eventos.publicar();
        return id;
    }

    /**
     *  Actualiza .
     *  @param id Identificador persistente del registro
     *  @param nombres Nombres
     *  @param colegiatura Colegiatura
     *  @param especialidad Especialidad
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void actualizar(final long id, final String nombres, final String
            colegiatura, final Long especialidad) {
        sesion.exigir(Rol.ADMINISTRADOR);
        String n = Validaciones.requerido(nombres, "Nombres",
                LONGITUD_MAXIMA_150);
        String c = Validaciones.texto(colegiatura, "Colegiatura",
                LONGITUD_MAXIMA_30, false);
        if (especialidad != null && repositorio
                .buscarEspecialidad5(especialidad).isEmpty()) {
            throw new ReglaNegocioException("Especialidad inexistente.");
        }
        if (!c.isEmpty() && !repositorio.buscarVeterinario6(c, id).isEmpty()) {
            throw new ReglaNegocioException("Colegiatura ya registrada.");
        }
        if (repositorio.actualizarVeterinario7(n, c.isEmpty() ? null : c,
                especialidad, id) != 1) {
            throw new ReglaNegocioException("Veterinario inexistente.");
        }
        eventos.publicar();
    }
}

