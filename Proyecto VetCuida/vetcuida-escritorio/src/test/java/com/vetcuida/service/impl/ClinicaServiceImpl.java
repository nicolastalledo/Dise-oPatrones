package com.vetcuida.service.impl;
import com.vetcuida.service.*;import com.vetcuida.model.*;import com.vetcuida.repository.*;import com.vetcuida.repository.impl.*;import com.vetcuida.security.Sesion;import com.vetcuida.pattern.observer.EventosClinica;import java.time.*;import java.util.*;
/** Adaptador de compatibilidad de avances anteriores. La interfaz grafica usa contratos segregados. */
public class ClinicaServiceImpl implements ClinicaService {
 public void cambiarCita(long id,AccionCita accion){agenda.cambiarCita(id,accion);}
 private final PacientesService pacientes;private final AgendaService agenda;private final MembresiasService membresias;private final ConsultaService consulta;private final VacunacionService vacunas;private final ConsultaDatos lecturas;
 public ClinicaServiceImpl(PacientesService p,DatosRepository d,Sesion s,EventosClinica e){pacientes=p;agenda=new AgendaServiceImpl(d,s,e);membresias=new MembresiasServiceImpl(d,s,e);consulta=new ConsultaServiceImpl(d,s,e);vacunas=new VacunacionServiceImpl(d,s,e);lecturas=new ConsultaDatosImpl(new CatalogoLecturasJdbc(d),s);}
 public Map<String,Object> resumen(){return lecturas.resumen();}public List<Map<String,Object>> listar(String m){return lecturas.listar(m);}
 public void propietario(String dni,String nombre,String telefono){var p=new Propietario();p.setDni(dni);p.setNombres(nombre);p.setTelefono(telefono);pacientes.guardar(p);}
 public void mascota(long p,String nombre,String especie,String raza){var m=new Mascota();m.setPropietarioId(p);m.setNombre(nombre);m.setEspecie(especie);m.setRaza(raza);pacientes.guardar(m);}
 public void cita(long m,long v,LocalDateTime f,String motivo){agenda.cita(m,v,f,motivo);}public void cambiarCita(long id,String a){agenda.cambiarCita(id,a);}public void reprogramar(long id,LocalDateTime f){agenda.reprogramar(id,f);}public long atender(long id,String d,String i){return agenda.atender(id,d,i);}
 public void membresia(long p,long plan,LocalDate i,LocalDate f){membresias.membresia(p,plan,i,f);}public java.math.BigDecimal descuento(long p){return membresias.descuento(p);}
 public void consulta(long m,long v,String motivo,String dx,String in){consulta.consulta(m,v,motivo,dx,in);}public void vacunacion(long m,long vacuna,long v,LocalDate f,LocalDate p,String lote){vacunas.vacunacion(m,vacuna,v,f,p,lote);}
}
