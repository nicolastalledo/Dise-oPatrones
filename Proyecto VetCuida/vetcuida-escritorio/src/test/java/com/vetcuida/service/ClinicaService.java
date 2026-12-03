package com.vetcuida.service;
import java.util.*;
import java.time.*;
public interface ClinicaService extends AgendaService {
    Map<String,Object> resumen();
    List<Map<String,Object>> listar(String modulo);
    void propietario(String dni,String nombres,String telefono);
    void mascota(long propietario,String nombre,String especie,String raza);
    void cita(long mascota,long veterinario,LocalDateTime fecha,String motivo);
    void cambiarCita(long id,String accion);
    void membresia(long propietario,long plan,LocalDate inicio,LocalDate fin);
    void consulta(long mascota,long veterinario,String motivo,String diagnostico,String indicaciones);
    void vacunacion(long mascota,long vacuna,long veterinario,LocalDate fecha,LocalDate proxima,String lote);
    java.math.BigDecimal descuento(long propietario);
}
