package com.vetcuida.service;
import com.vetcuida.dto.LineaReceta;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
public interface SeguimientoService {
List<Map<String,Object>> listar(String modulo);
    long medicamento(String nombre,String presentacion,String concentracion);
    long receta(long consulta,String observaciones,List<LineaReceta> lineas);
    long signos(long consulta,BigDecimal peso,BigDecimal temperatura,Integer pulso);
    long desparasitar(long mascota,long veterinario,String producto,LocalDate aplicacion,LocalDate proxima);
    void chip(long mascota,String numero,LocalDate fecha);
    long corregir(long consulta,String motivo,String nota);
    void anularPresupuesto(long id,String motivo);
    List<Map<String,Object>> detallePresupuesto(long id);
}
