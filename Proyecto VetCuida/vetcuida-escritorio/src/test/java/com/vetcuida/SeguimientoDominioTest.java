package com.vetcuida;
import com.vetcuida.model.Rol;
import com.vetcuida.pattern.observer.EventosClinica;
import com.vetcuida.repository.impl.SeguimientoRepositoryJdbc;
import com.vetcuida.service.impl.SeguimientoPacienteServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
class SeguimientoDominioTest {
    @Test @DisplayName("Diagnosticos: guarda una entidad adicional sin sobrescribir la consulta original")
    void diagnosticoAdicional() throws Exception {
        var f=new ClinicaIntegrationTest();f.iniciar();long mascota=f.mascota();
        f.servicio.consulta(mascota,f.vet(),"Control","Diagnostico original","Seguimiento");
        long consulta=((Number)f.datos.consultar("SELECT id FROM consulta_veterinaria").get(0).get("id")).longValue();
        var s=new SeguimientoPacienteServiceImpl(new SeguimientoRepositoryJdbc(f.datos),f.sesion,new EventosClinica());
        long id=s.diagnostico(consulta,"Observacion adicional","DEMO");
        assertEquals(id,s.diagnosticos().get(0).getId());
        assertEquals("Observacion adicional",s.diagnosticos().get(0).getDescripcion());
        assertEquals("Diagnostico original",f.datos.consultar("SELECT diagnostico FROM consulta_veterinaria WHERE id=?",consulta).get(0).get("diagnostico"));
        assertThrows(RuntimeException.class,()->s.diagnostico(99999,"Invalido",""));
    }
    @Test @DisplayName("Seguimiento: persiste pendiente, permite atender una vez y protege por rol")
    void recordatorioAtendido() throws Exception {
        var f=new ClinicaIntegrationTest();f.iniciar();long mascota=f.mascota();
        var s=new SeguimientoPacienteServiceImpl(new SeguimientoRepositoryJdbc(f.datos),f.sesion,new EventosClinica());
        long id=s.recordatorio(mascota,"Contactar para control",LocalDate.now().plusDays(3));
        assertFalse(s.recordatorios().get(0).isAtendido());
        assertEquals(LocalDate.now().plusDays(3),s.recordatorios().get(0).getFecha());
        s.atender(id);assertTrue(s.recordatorios().get(0).isAtendido());
        assertThrows(RuntimeException.class,()->s.atender(id));
        f.sesion.iniciar("recepcion",Rol.RECEPCION);
        assertThrows(RuntimeException.class,s::recordatorios);
        assertThrows(RuntimeException.class,()->s.recordatorio(mascota,"Control",LocalDate.now()));
    }
}
