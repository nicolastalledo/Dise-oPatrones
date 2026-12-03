package com.vetcuida.repository;

import com.vetcuida.model.Cita;
import com.vetcuida.model.ConsultaVeterinaria;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Persistencia del modulo: operaciones de escritura reciben entidades.
 */
public interface AgendaRepository {

    /**
     * Consulta registro1.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarRegistro1(String tabla, long id);

    /**
     * Ejecuta la operacion de bloquear veterinario.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> bloquearVeterinario(long id);

    /**
     * Ejecuta la operacion de bloquear mascota.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> bloquearMascota(long id);

    /**
     * Consulta cruces.
     * @param veterinario Veterinario
     * @param mascota Mascota
     * @param desde Desde
     * @param hasta Hasta
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarCruces(long veterinario, long mascota,
            LocalDateTime desde, LocalDateTime hasta);

    /**
     * Persiste cita.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarCita(Cita registro);

    /**
     * Consulta estado.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarEstado(long id);

    /**
     * Ejecuta la operacion de cambiar estado.
     * @param siguiente Siguiente
     * @param id Identificador persistente del registro
     * @param anterior Anterior
     * @return resultado de la operacion
     */
    int cambiarEstado(String siguiente, long id, String anterior);

    /**
     * Ejecuta la operacion de bloquear cita.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> bloquearCita(long id);

    /**
     * Ejecuta la operacion de bloquear veterinario seleccionado.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> bloquearVeterinarioSeleccionado(long id);

    /**
     * Ejecuta la operacion de bloquear mascota seleccionada.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> bloquearMascotaSeleccionada(long id);

    /**
     * Consulta cruces excepto.
     * @param id Identificador persistente del registro
     * @param mascota Mascota
     * @param veterinario Veterinario
     * @param desde Desde
     * @param hasta Hasta
     * @return resultado de la operacion
     */
    List<Map<String, Object>> buscarCrucesExcepto(long id, long mascota, long
            veterinario, LocalDateTime desde, LocalDateTime hasta);

    /**
     * Ejecuta la operacion de reprogramar.
     * @param fecha Fecha
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    int reprogramar(LocalDateTime fecha, long id);

    /**
     * Ejecuta la operacion de bloquear cita para atender.
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    List<Map<String, Object>> bloquearCitaParaAtender(long id);

    /**
     * Persiste consulta.
     * @param registro Registro
     * @return resultado de la operacion
     */
    long guardarConsulta(ConsultaVeterinaria registro);

    /**
     * Ejecuta la operacion de marcar atendida.
     * @param estado Estado
     * @param id Identificador persistente del registro
     * @return resultado de la operacion
     */
    int marcarAtendida(String estado, long id);
}

