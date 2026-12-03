package com.vetcuida.service.impl;
import com.vetcuida.dto.Cotizacion;
import com.vetcuida.service.*;import com.vetcuida.repository.*;import com.vetcuida.repository.impl.*;import com.vetcuida.security.Sesion;import com.vetcuida.pattern.observer.EventosClinica;import java.time.*;import java.util.*;
/** Compatibilidad para pruebas de avances anteriores. Las reglas estan en servicios por modulo. */
public class OperacionesServiceImpl implements OperacionesService {
 private final AgendaService agenda;private final TratamientosService tratamientos;private final PresupuestosService presupuestos;private final EsperaService espera;private final ConsultaDatos lecturas;
 public OperacionesServiceImpl(DatosRepository d,Sesion s,EventosClinica e){agenda=new AgendaServiceImpl(d,s,e);tratamientos=new TratamientosServiceImpl(d,s,e);presupuestos=new PresupuestosServiceImpl(d,s,e);espera=new EsperaServiceImpl(d,s,e);lecturas=new ConsultaDatosImpl(new CatalogoLecturasJdbc(d),s);}
 public void reprogramar(long id,LocalDateTime f){agenda.reprogramar(id,f);}public long atender(long id,String dx,String in){return agenda.atender(id,dx,in);}public long tratamiento(long c,String t,LocalDate i,LocalDate f){return tratamientos.tratamiento(c,t,i,f);}public Cotizacion cotizar(long m,boolean a,boolean c){return presupuestos.cotizar(m,a,c);}public long guardarPresupuesto(long m,boolean a,boolean c){return presupuestos.guardarPresupuesto(m,a,c);}public long agregarEspera(long m,boolean u,String t){return espera.agregarEspera(m,u,t);}public void cerrarEspera(long id){espera.cerrarEspera(id);}public List<Map<String,Object>> listar(String m){return lecturas.listar(m);}
}
