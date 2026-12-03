package com.vetcuida.service.impl;
import com.vetcuida.service.*;import com.vetcuida.repository.DatosRepository;import com.vetcuida.security.Sesion;import com.vetcuida.pattern.observer.EventosClinica;import com.vetcuida.model.Rol;import java.util.*;import java.math.BigDecimal;
/** Adaptador exclusivo de pruebas historicas. */
public class AdministracionServiceImpl implements AdministracionService {
 private final UsuariosService usuarios;private final CatalogosService catalogos;
 public AdministracionServiceImpl(DatosRepository d,Sesion s,EventosClinica e){usuarios=new UsuariosServiceImpl(d,s,e);catalogos=new CatalogosServiceImpl(d,s,e);}
 public List<Map<String,Object>> usuarios(){return usuarios.usuarios();}public long crearUsuario(String n,String p,Rol r,char[] c){return usuarios.crearUsuario(n,p,r,c);}public void activar(long id,boolean a){usuarios.activar(id,a);}public void cambiarClave(char[] a,char[] n){usuarios.cambiarClave(a,n);}
 public List<Map<String,Object>> catalogo(String t){return catalogos.catalogo(t);}public long vacuna(String n,String e){return catalogos.vacuna(n,e);}public long plan(String n,BigDecimal d,int p){return catalogos.plan(n,d,p);}public void editarVacuna(long id,String n,String e){catalogos.editarVacuna(id,n,e);}public void editarPlan(long id,String n,BigDecimal d,int p){catalogos.editarPlan(id,n,d,p);}
}