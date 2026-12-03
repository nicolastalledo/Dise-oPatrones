package com.vetcuida;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.vetcuida.model.*;
import com.vetcuida.service.*;
import com.vetcuida.service.impl.*;
import com.vetcuida.repository.impl.*;
import com.vetcuida.pattern.observer.EventosClinica;
import com.vetcuida.pattern.proxy.*;
import com.vetcuida.ui.component.CampoFecha;
import com.vetcuida.config.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import javax.swing.SwingUtilities;
class Avance04Test {
    ClinicaIntegrationTest f;
    PacientesService pacientes;
    SeguimientoService seguimiento;
    AdministracionService admin;
    @BeforeEach void iniciar()throws Exception {
        f=new ClinicaIntegrationTest();
        f.iniciar();
        var e=new EventosClinica();
        pacientes=new PacientesServiceImpl(new PacientesRepositoryJdbc(f.datos),f.sesion,e);
        seguimiento=new SeguimientoServiceImpl(f.datos,f.sesion,e);
        admin=new AdministracionServiceImpl(f.datos,f.sesion,e);
    }
    long consulta() {
        long m=f.mascota();
        f.servicio.consulta(m,f.vet(),"Control","Original","Observar");
        return ((Number)f.servicio.listar("Consultas").get(0).get("id")).longValue();
    }
    long mascotaDeConsulta(long c) {
        return ((Number)f.datos.consultar("SELECT mascota_id FROM consulta_veterinaria WHERE id=?",c).get(0).get("mascota_id")).longValue();
    }
    @Test @DisplayName("Calendario: permite fecha manual y seleccion de dia bisiesto")void calendario()throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            var c=new CampoFecha("",false);c.campo().setText("2024-02-29");assertEquals(LocalDate.of(2024,2,29),c.fecha());c.seleccionar(LocalDate.of(2026,12,1));assertEquals("2026-12-01",c.campo().getText());
        }
        );
    }
    @Test @DisplayName("Calendario: rechaza fecha imposible y conserva el texto hasta corregirlo")void fechaInvalida()throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            var c=new CampoFecha("2026-02-30",false);assertThrows(java.time.DateTimeException.class,c::fecha);assertEquals("2026-02-30",c.campo().getText());
        }
        );
    }
    @Test @DisplayName("Calendario con hora: seleccionar otro dia conserva la hora escrita")void hora()throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            var c=new CampoFecha("2026-11-22 15:45",true);c.seleccionar(LocalDate.of(2026,12,2));assertEquals("2026-12-02 15:45",c.campo().getText());
        }
        );
    }
    @Test @DisplayName("Calendario: permite limpiar fechas opcionales sin inventar un valor")void limpiar()throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            var c=new CampoFecha("2026-11-22",false);c.seleccionar(null);assertNull(c.fecha());assertEquals("",c.campo().getText());
        }
        );
    }
    @Test @DisplayName("Especie Otra: requiere detalle y lo conserva al editar")void especie() {
        long m=f.mascota();
        var mascota=pacientes.mascota(m);
        mascota.setEspecie("OTRO");
        assertThrows(RuntimeException.class,()->pacientes.guardar(mascota));
        mascota.setEspecieDetalle("Conejo");
        pacientes.guardar(mascota);
        assertEquals("Conejo",pacientes.mascota(m).getEspecieVisible());
        mascota.setEspecie("GATO");
        pacientes.guardar(mascota);
        assertEquals("",pacientes.mascota(m).getEspecieDetalle());
    }
    @Test @DisplayName("Receta: guarda varios medicamentos con dosis y frecuencia")void receta() {
        long c=consulta();
        long a=seguimiento.medicamento("Medicamento A","Presentacion A","Concentracion A"),b=seguimiento.medicamento("Medicamento B","Presentacion B","Concentracion B");
        long id=seguimiento.receta(c,"Indicaciones del veterinario",List.of(new com.vetcuida.dto.LineaReceta(a,"Dosis indicada","Frecuencia indicada","Periodo indicado"),new com.vetcuida.dto.LineaReceta(b,"Otra dosis","Otra frecuencia","Otro periodo")));
        assertEquals(2,seguimiento.listar("Detalle recetas").stream().filter(x->((Number)x.get("receta_id")).longValue()==id).count());
    }
    @Test @DisplayName("Receta incompleta: no deja una cabecera sin medicamentos")void recetaInvalida() {
        long c=consulta();
        assertThrows(RuntimeException.class,()->seguimiento.receta(c,"",List.of()));
        assertTrue(seguimiento.listar("Recetas").isEmpty());
    }
    @Test @DisplayName("Signos vitales: valida y guarda mediciones sin diagnosticar automaticamente")void signos() {
        long c=consulta();
        seguimiento.signos(c,new BigDecimal("5.40"),new BigDecimal("38.50"),100);
        assertEquals(1,seguimiento.listar("Signos vitales").size());
        assertThrows(RuntimeException.class,()->seguimiento.signos(c,null,null,null));
        assertThrows(RuntimeException.class,()->seguimiento.signos(c,new BigDecimal("-1"),null,null));
    }
    @Test @DisplayName("Desparasitacion: registra producto y fecha, proxima dosis opcional")void desparasitar() {
        long m=f.mascota();
        seguimiento.desparasitar(m,f.vet(),"Producto registrado",LocalDate.now(),null);
        assertEquals(1,seguimiento.listar("Desparasitaciones").size());
        assertThrows(RuntimeException.class,()->seguimiento.desparasitar(m,f.vet(),"Producto",LocalDate.now(),LocalDate.now().minusDays(1)));
    }
    @Test @DisplayName("Chip: conserva 15 digitos y actualiza sin duplicar la mascota")void chip() {
        long m=f.mascota();
        seguimiento.chip(m,"001234567890123",LocalDate.now());
        seguimiento.chip(m,"001234567890124",LocalDate.now());
        assertEquals(1,seguimiento.listar("Chips").size());
        assertEquals("001234567890124",seguimiento.listar("Chips").get(0).get("numero"));
        assertThrows(RuntimeException.class,()->seguimiento.chip(m,"123",LocalDate.now()));
    }
    @Test @DisplayName("Correccion clinica: agrega autor y nota sin sobrescribir el diagnostico")void corregir() {
        long c=consulta();
        seguimiento.corregir(c,"Aclaracion","Nota complementaria");
        assertEquals("Original",f.datos.consultar("SELECT diagnostico FROM consulta_veterinaria WHERE id=?",c).get(0).get("diagnostico"));
        assertEquals("admin",seguimiento.listar("Correcciones").get(0).get("usuario"));
        var proxy=new HistorialProtegido(new HistorialReal(f.datos),f.sesion);
        assertTrue(proxy.consultar(mascotaDeConsulta(c)).get(0).get("notas_aclaratorias").toString().contains("Nota complementaria"));
    }
    @Test @DisplayName("Membresias: renovaciones conservan sus periodos anteriores")void renovaciones() {
        long p=f.propietario();
        long plan=((Number)f.datos.consultar("SELECT id FROM plan_membresia WHERE nombre='VIP'").get(0).get("id")).longValue();
        f.servicio.membresia(p,plan,LocalDate.now(),LocalDate.now().plusMonths(1));
        f.servicio.membresia(p,plan,LocalDate.now(),LocalDate.now().plusMonths(2));
        assertEquals(2,seguimiento.listar("Historial membresias").size());
    }
    @Test @DisplayName("Presupuesto: anulacion conserva cabecera, detalle y motivo")void anular() {
        long m=f.mascota();
        var ops=new OperacionesServiceImpl(f.datos,f.sesion,new EventosClinica());
        long id=ops.guardarPresupuesto(m,true,false);
        seguimiento.anularPresupuesto(id,"Cliente desistio");
        assertEquals("ANULADO",ops.listar("Presupuestos guardados").get(0).get("estado"));
        assertEquals(2,seguimiento.detallePresupuesto(id).size());
        assertThrows(RuntimeException.class,()->seguimiento.anularPresupuesto(id,"Otra vez"));
    }
    @Test @DisplayName("Catalogos: edita vacuna y plan con validacion de porcentajes")void catalogos() {
        long vacuna=((Number)admin.catalogo("Vacunas").get(0).get("id")).longValue();
        admin.editarVacuna(vacuna,"Nombre actualizado","PERRO");
        long plan=((Number)admin.catalogo("Planes").get(0).get("id")).longValue();
        admin.editarPlan(plan,"Plan actualizado",new BigDecimal("3.50"),1);
        assertTrue(admin.catalogo("Vacunas").stream().anyMatch(v->v.get("nombre").equals("Nombre actualizado")));
        assertThrows(RuntimeException.class,()->admin.editarPlan(plan,"Nombre",new BigDecimal("200"),1));
    }
    @Test @DisplayName("Respaldo: genera SQL y permite recuperar registros en una base nueva")void respaldo(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir)throws Exception {
        f.propietario();
        var destino=dir.resolve("copia.sql");
        new RespaldoServiceImpl(f.datos,f.sesion).crear(destino);
        assertTrue(java.nio.file.Files.size(destino)>0);
        var copia=new DatosRepositoryJdbc(new Conexion("jdbc:h2:mem:restaurada"+UUID.randomUUID()+";DB_CLOSE_DELAY=-1","sa",""));
        copia.ejecutar("RUNSCRIPT FROM '"+destino.toString().replace("'","''")+"'");
        assertEquals("12345678",copia.consultar("SELECT dni FROM propietario").get(0).get("dni"));
        assertThrows(RuntimeException.class,()->new RespaldoServiceImpl(f.datos,f.sesion).crear(destino));
    }
    @Test @DisplayName("Permisos: recepcion no registra recetas ni lee notas clinicas")void permisos() {
        f.sesion.iniciar("recepcion",Rol.RECEPCION);
        assertThrows(RuntimeException.class,()->seguimiento.receta(1,"",List.of()));
        assertThrows(RuntimeException.class,()->seguimiento.listar("Correcciones"));
        assertThrows(RuntimeException.class,()->new RespaldoServiceImpl(f.datos,f.sesion).crear(java.nio.file.Path.of("copia.sql")));
    }
    @Test @DisplayName("Documento: especie especifica y notas se presentan en ficha y constancia")void documentos() {
        long c=consulta();
        long m=mascotaDeConsulta(c);
        var mascota=pacientes.mascota(m);
        mascota.setEspecie("OTRO");
        mascota.setEspecieDetalle("Conejo");
        pacientes.guardar(mascota);
        seguimiento.corregir(c,"Aclaracion","Nota visible");
        var documentos=new DocumentosServiceImpl(pacientes,new HistorialProtegido(new HistorialReal(f.datos),f.sesion),new ClinicaConfiguracionServiceImpl(f.datos,f.sesion));
        assertTrue(documentos.generar(m,false,false).contains("Especie: Conejo"));
        assertTrue(documentos.generar(m,true,true).contains("Nota visible"));
    }
    @Test @DisplayName("Proximas dosis: incluye vacunas y desparasitaciones con seguimiento")void proximas() {
        long m=f.mascota();
        long vacuna=((Number)f.datos.consultar("SELECT id FROM vacuna").get(0).get("id")).longValue();
        f.servicio.vacunacion(m,vacuna,f.vet(),LocalDate.now(),LocalDate.now().plusDays(5),"LOTE");
        seguimiento.desparasitar(m,f.vet(),"Producto",LocalDate.now(),LocalDate.now().plusDays(7));
        var ops=new OperacionesServiceImpl(f.datos,f.sesion,new EventosClinica());
        assertEquals(2,ops.listar("Proximas dosis").size());
        assertTrue(ops.listar("Proximas dosis").stream().anyMatch(x->x.get("tipo").equals("DESPARASITACION")));
    }
}
