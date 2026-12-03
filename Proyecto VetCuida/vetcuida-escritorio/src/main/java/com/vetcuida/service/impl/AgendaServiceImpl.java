package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.AccionCita;
import com.vetcuida.model.Cita;
import com.vetcuida.model.ConsultaVeterinaria;
import com.vetcuida.model.EstadoCita;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.pattern.singleton.ConfiguracionVetCuida;
import com.vetcuida.pattern.state.EstadoDeCita;
import com.vetcuida.repository.AgendaRepository;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.impl.AgendaRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.AgendaService;
import com.vetcuida.validation.Validaciones;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de agenda service impl.
 */
@Service
public final class AgendaServiceImpl implements AgendaService {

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
    private final AgendaRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public AgendaServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos, final
            AgendaRepository valorRepositorio) {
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
    public AgendaServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                AgendaRepositoryJdbc(valorDatos));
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
     * Ejecuta la operacion de requerido.
     * @param s S
     * @param max Max
     * @return resultado de la operacion
     */
    private String requerido(final String s, final int max) {
        return requerido(s, "Campo", max);
    }

    /**
     *  Ejecuta la operacion de cita.
     *  @param mascota Mascota
     *  @param veterinario Veterinario
     *  @param fecha Fecha
     *  @param motivoEntrada Motivo entrada
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public synchronized void cita(final long mascota, final long veterinario,
            final LocalDateTime fecha, final String motivoEntrada) {
        String motivo = motivoEntrada;
        sesion.exigirRecepcion();
        existe("mascota", mascota);
        existe("veterinario", veterinario);
        if (fecha == null || !fecha.isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("Seleccione una fecha futura.");
        }
        motivo = requerido(motivo, "Motivo", LONGITUD_MAXIMA_500);
        // Turnos de 30 minutos: evita solapamiento de paciente o veterinario
        // en este proceso.
        String motivoValidado = motivo;
        datos.enTransaccion(d -> {
            repositorio.bloquearVeterinario(veterinario);
            repositorio.bloquearMascota(mascota);
            if (!repositorio.buscarCruces(veterinario, mascota, fecha
                    .minusMinutes(ConfiguracionVetCuida.getInstance()
                    .minutosTurno()), fecha.plusMinutes(ConfiguracionVetCuida
                    .getInstance().minutosTurno())).isEmpty()) {
                throw new ReglaNegocioException("El paciente o veterinario "
                        + "tiene otra cita en el " + "intervalo de turno "
                        + "configurado.");
            }
            repositorio.guardarCita(Cita.paraRegistro1(mascota, veterinario,
                    fecha, motivoValidado));
            return null;
        });
        eventos.publicar();
    }

    /**
     *  Ejecuta la operacion de cambiar cita.
     *  @param id Identificador persistente del registro
     *  @param accion Accion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void cambiarCita(final long id, final AccionCita accion) {
        if (accion == null) {
            throw new ReglaNegocioException("Seleccione una accion de agenda.");
        }
        if (accion == AccionCita.ATENDER) {
            throw new ReglaNegocioException("Registre la consulta desde "
                    + "Atender para completar la " + "cita.");
        } else {
            sesion.exigirRecepcion();
        }
        var filas = repositorio.buscarEstado(id);
        if (filas.isEmpty()) {
            throw new ReglaNegocioException("Cita inexistente.");
        }
        String anterior = filas.get(0).get("estado").toString();
        var estado = EstadoDeCita.de(EstadoCita.valueOf(anterior));
        EstadoCita siguiente = switch (accion) {
            case CONFIRMAR ->
                estado.confirmar();
            case CANCELAR ->
                estado.cancelar();
            case ATENDER ->
                estado.atender();
        };
        if (repositorio.cambiarEstado(siguiente.name(), id, anterior) != 1) {
            throw new ReglaNegocioException("La cita cambio. Actualice la "
                    + "agenda.");
        }
        eventos.publicar();
    }

    /**
     *  Ejecuta la operacion de reprogramar.
     *  @param id Identificador persistente del registro
     *  @param fecha Fecha
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void reprogramar(final long id, final LocalDateTime fecha) {
        sesion.exigirRecepcion();
        if (fecha == null || !fecha.isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException("Seleccione una fecha futura.");
        }
        datos.enTransaccion(d -> {
            var cita = repositorio.bloquearCita(id);
            if (cita.isEmpty()) {
                throw new ReglaNegocioException("Cita inexistente.");
            }
            var c = cita.get(0);
            repositorio.bloquearVeterinarioSeleccionado(((Number) c
                    .get("veterinario_id")).longValue());
            repositorio.bloquearMascotaSeleccionada(((Number) c
                    .get("mascota_id")).longValue());
            if (!Set.of(EstadoCita.PROGRAMADA, EstadoCita.CONFIRMADA)
                    .contains(EstadoCita.valueOf(c.get("estado").toString()))) {
                throw new ReglaNegocioException("Solo se reprograman citas "
                        + "pendientes.");
            }
            if (!repositorio.buscarCrucesExcepto(id, ((Number) c
                    .get("mascota_id")).longValue(), ((Number) c
                    .get("veterinario_id")).longValue(), fecha
                    .minusMinutes(ConfiguracionVetCuida.getInstance()
                    .minutosTurno()), fecha.plusMinutes(ConfiguracionVetCuida
                    .getInstance().minutosTurno())).isEmpty()) {
                throw new ReglaNegocioException("La nueva hora se cruza con "
                        + "otra cita.");
            }
            repositorio.reprogramar(fecha, id);
            return null;
        });
        eventos.publicar();
    }

    /**
     *  Ejecuta la operacion de atender.
     *  @param id Identificador persistente del registro
     *  @param diagnostico Diagnostico
     *  @param indicaciones Indicaciones
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long atender(final long id, final String diagnostico, final String
            indicaciones) {
        sesion.exigirClinico();
        String dx = requerido(diagnostico, LONGITUD_MAXIMA_2000);
        String in = requerido(indicaciones, LONGITUD_MAXIMA_3000);
        long consulta = datos.enTransaccion(d -> {
            var filas = repositorio.bloquearCitaParaAtender(id);
            if (filas.isEmpty()) {
                throw new ReglaNegocioException("Cita inexistente.");
            }
            var c = filas.get(0);
            EstadoCita nuevo = EstadoDeCita.de(EstadoCita.valueOf(c
                    .get("estado").toString())).atender();
            long registro = repositorio.guardarConsulta(ConsultaVeterinaria
                    .paraRegistro1(id, ((Number) (Object) (((Number) c
                    .get("mascota_id")).longValue())).longValue(), ((Number)
                    (Object) (((Number) c.get("veterinario_id")).longValue()))
                    .longValue(), LocalDateTime.now(), Objects.toString(c
                    .get("motivo"), null), dx, in));
            repositorio.marcarAtendida(nuevo.name(), id);
            return registro;
        });
        eventos.publicar();
        return consulta;
    }
}

