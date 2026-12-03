package com.vetcuida.service;
import com.vetcuida.dto.Cotizacion;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
public interface OperacionesService {
void reprogramar(long cita,LocalDateTime fecha);
    long atender(long cita,String diagnostico,String indicaciones);
    long tratamiento(long consulta,String descripcion,LocalDate inicio,LocalDate fin);
    Cotizacion cotizar(long mascota,boolean analisis,boolean curacion);
    long guardarPresupuesto(long mascota,boolean analisis,boolean curacion);
    long agregarEspera(long mascota,boolean urgente,String motivo);
    void cerrarEspera(long solicitud);
    List<Map<String,Object>> listar(String modulo);
}
