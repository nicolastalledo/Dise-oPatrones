package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.HistorialMembresia;
import com.vetcuida.model.Membresia;
import com.vetcuida.model.Rol;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.MembresiasRepository;
import com.vetcuida.repository.impl.MembresiasRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.MembresiasService;
import com.vetcuida.validation.Validaciones;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de membresias service impl.
 */
@Service
public final class MembresiasServiceImpl implements MembresiasService {

    /**
     * Puerto de persistencia del modulo.
     */
    private final MembresiasRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public MembresiasServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos, final
            MembresiasRepository valorRepositorio) {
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
    public MembresiasServiceImpl(final DatosRepository valorDatos, final
            Sesion valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                MembresiasRepositoryJdbc(valorDatos));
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
     * Ejecuta la operacion de conectado.
     */
    private void conectado() {
        sesion.exigir(Rol.values());
    }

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
     *  Ejecuta la operacion de membresia.
     *  @param propietario Propietario
     *  @param plan Plan
     *  @param inicio Inicio
     *  @param fin Fin
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void membresia(final long propietario, final long plan, final
            LocalDate inicio, final LocalDate fin) {
        sesion.exigirRecepcion();
        existe("propietario", propietario);
        existe("plan_membresia", plan);
        if (inicio == null || fin == null || fin.isBefore(inicio)) {
            throw new ReglaNegocioException("La vigencia es invalida.");
        }
        datos.enTransaccion(d -> {
            repositorio.actualizarMembresia2(Membresia.paraRegistro1(((Number)
                    (Object) (propietario)).longValue(), ((Number) (Object)
                    (plan)).longValue(), inicio, fin));
            repositorio.guardarHistorialMembresia3(HistorialMembresia
                    .paraRegistro1(((Number) (Object) (propietario))
                    .longValue(), ((Number) (Object) (plan)).longValue(),
                    inicio, fin, LocalDateTime.now()));
            return null;
        });
        eventos.publicar();
    }

    /**
     *  Ejecuta la operacion de descuento.
     *  @param propietario Propietario
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public BigDecimal descuento(final long propietario) {
        conectado();
        var f = repositorio.buscarMembresia4(propietario);
        return f.isEmpty() ? BigDecimal.ZERO : new BigDecimal(f.get(0)
                .get("descuento").toString());
    }
}

