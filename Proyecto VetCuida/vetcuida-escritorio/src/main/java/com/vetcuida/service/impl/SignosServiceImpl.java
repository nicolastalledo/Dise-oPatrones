package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.SignoVital;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.SignosRepository;
import com.vetcuida.repository.impl.SignosRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.SignosService;
import com.vetcuida.validation.Validaciones;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de signos service impl.
 */
@Service
public final class SignosServiceImpl implements SignosService {

    /**
     * Valor de limite signos 999.
     */
    private static final int LIMITE_SIGNOS_999 = 999;

    /**
     * Puerto de persistencia del modulo.
     */
    private final SignosRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public SignosServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos, final
            SignosRepository valorRepositorio) {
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
    public SignosServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                SignosRepositoryJdbc(valorDatos));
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
     *  Ejecuta la operacion de signos.
     *  @param consulta Consulta
     *  @param peso Peso
     *  @param temperatura Temperatura
     *  @param pulso Pulso
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long signos(final long consulta, final BigDecimal peso, final
            BigDecimal temperatura, final Integer pulso) {
        sesion.exigirClinico();
        existe("consulta_veterinaria", consulta);
        if (peso == null && temperatura == null && pulso == null) {
            throw new ReglaNegocioException("Ingrese al menos una medicion.");
        }
        decimal(peso, new BigDecimal("999999.99"));
        decimal(temperatura, new BigDecimal("99.99"));
        if (pulso != null && (pulso <= 0 || pulso > LIMITE_SIGNOS_999)) {
            throw new ReglaNegocioException("Frecuencia: entero positivo de "
                    + "hasta tres cifras.");
        }
        long id = repositorio.guardarSignoVital2(SignoVital
                .paraRegistro1(((Number) (Object) (consulta)).longValue(),
                peso, temperatura, pulso));
        eventos.publicar();
        return id;
    }

    /**
     * Ejecuta la operacion de decimal.
     * @param valor Valor
     * @param max Max
     */
    private void decimal(final BigDecimal valor, final BigDecimal max) {
        if (valor != null && (valor.signum() <= 0 || valor.compareTo(max) > 0
                || valor.scale() > 2)) {
            throw new ReglaNegocioException("Medicion: numero positivo con "
                    + "hasta dos decimales.");
        }
    }
}

