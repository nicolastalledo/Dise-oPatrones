package com.vetcuida.service;
import com.vetcuida.model.Rol;
import java.util.*;
import java.math.BigDecimal;
public interface AdministracionService {
    List<Map<String,Object>> usuarios();
    List<Map<String,Object>> catalogo(String tipo);
    void editarVacuna(long id,String nombre,String especie);
    void editarPlan(long id,String nombre,BigDecimal descuento,int prioridad);
    long crearUsuario(String nombre,String nombres,Rol rol,char[] clave);
    void activar(long id,boolean activo);
    void cambiarClave(char[] actual,char[] nueva);
    long vacuna(String nombre,String especie);
    long plan(String nombre,BigDecimal descuento,int prioridad);
}
