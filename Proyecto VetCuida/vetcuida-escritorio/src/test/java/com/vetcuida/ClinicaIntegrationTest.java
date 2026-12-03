package com.vetcuida;
import com.vetcuida.config.*;
import com.vetcuida.repository.impl.*;
import com.vetcuida.service.*;
import com.vetcuida.service.impl.*;
import com.vetcuida.security.*;
import com.vetcuida.model.*;
import com.vetcuida.pattern.observer.*;
import com.vetcuida.pattern.proxy.*;
import com.vetcuida.pattern.command.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
class ClinicaIntegrationTest {
    DatosRepositoryJdbc datos;
    Sesion sesion;
    ClinicaService servicio;
    AutenticacionService auth;
    @BeforeEach void iniciar() throws Exception {
        datos=new DatosRepositoryJdbc(new Conexion("jdbc:h2:mem:"+UUID.randomUUID()+";DB_CLOSE_DELAY=-1","sa",""));
        new Inicializador(datos).iniciar();
        sesion=new Sesion();
        sesion.iniciar("admin",Rol.ADMINISTRADOR);
        servicio=new ClinicaServiceImpl(new PacientesServiceImpl(new PacientesRepositoryJdbc(datos),sesion,new EventosClinica()),datos,sesion,new EventosClinica());
        auth=new AutenticacionService(datos,sesion);
    }
    long propietario() {
        servicio.propietario("12345678","David Demo","987654321");
        return ((Number)datos.consultar("SELECT id FROM propietario").get(0).get("id")).longValue();
    }
    long mascota() {
        long p=propietario();
        servicio.mascota(p,"Luna","PERRO","Mestizo");
        return ((Number)datos.consultar("SELECT id FROM mascota").get(0).get("id")).longValue();
    }
    long vet() {
        return ((Number)datos.consultar("SELECT id FROM veterinario").get(0).get("id")).longValue();
    }
    @Test @DisplayName("Esquema: existen 25 tablas base y dos tablas de trazabilidad") void esquema() {
        assertEquals(27,((Number)datos.consultar("SELECT COUNT(*) n FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA='PUBLIC' AND TABLE_TYPE='BASE TABLE' AND TABLE_NAME<>'SCHEMA_VERSION'").get(0).get("n")).intValue());
    }
    @Test @DisplayName("Propietarios: rechaza DNI duplicado y conserva un registro") void duplicado() {
        propietario();
        assertThrows(RuntimeException.class,()->servicio.propietario("12345678","Otro","987654321"));
        assertEquals(1,servicio.listar("Propietarios").size());
    }
    @Test @DisplayName("Mascotas: rechaza propietario inexistente") void referencia() {
        assertThrows(RuntimeException.class,()->servicio.mascota(999,"Luna","PERRO",""));
        assertTrue(servicio.listar("Mascotas").isEmpty());
    }
    @Test @DisplayName("Seguridad: recepcion no puede registrar consultas") void permisos() {
        long m=mascota();
        sesion.iniciar("recepcion",Rol.RECEPCION);
        assertThrows(RuntimeException.class,()->servicio.consulta(m,vet(),"Control","Normal","Control anual"));
    }
    @Test @DisplayName("Login: autentica y limpia la clave recibida") void login() {
        char[] clave="VetCuida2026!".toCharArray();
        auth.ingresar("veterinario",clave);
        assertEquals(Rol.VETERINARIO,sesion.rol());
        for(char c:clave)assertEquals('\0',c);
    }
    @Test @DisplayName("Login: rechaza clave incorrecta") void loginInvalido() {
        assertThrows(RuntimeException.class,()->auth.ingresar("admin","otra".toCharArray()));
    }
    @Test @DisplayName("Agenda: rechaza fecha pasada") void pasado() {
        long m=mascota();
        assertThrows(RuntimeException.class,()->servicio.cita(m,vet(),LocalDateTime.now().minusDays(1),"Control"));
    }
    @Test @DisplayName("Agenda: bloquea solapamientos de 30 minutos") void solapamiento() {
        long m=mascota();
        var f=LocalDateTime.now().plusDays(1);
        servicio.cita(m,vet(),f,"Control");
        assertThrows(RuntimeException.class,()->servicio.cita(m,vet(),f.plusMinutes(15),"Otro"));
        assertEquals(1,servicio.listar("Agenda").size());
    }
    @Test @DisplayName("Command y State: confirma, atiende y rechaza cancelar una cita atendida") void estados() {
        long m=mascota();
        servicio.cita(m,vet(),LocalDateTime.now().plusDays(1),"Control");
        long id=((Number)servicio.listar("Agenda").get(0).get("id")).longValue();
        var inv=new Invocador();
        inv.ejecutar(new CambiarCita(servicio,id,"confirmar"));
        new OperacionesServiceImpl(datos,sesion,new EventosClinica()).atender(id,"Normal","Seguimiento");
        assertEquals("ATENDIDA",servicio.listar("Agenda").get(0).get("estado"));
        assertThrows(RuntimeException.class,()->servicio.cambiarCita(id,"cancelar"));
    }
    @Test @DisplayName("Membresia VIP vigente: aplica 10 por ciento y renueva sin duplicar") void membresia() {
        long p=propietario();
        long plan=((Number)datos.consultar("SELECT id FROM plan_membresia WHERE nombre='VIP'").get(0).get("id")).longValue();
        servicio.membresia(p,plan,LocalDate.now(),LocalDate.now().plusMonths(1));
        servicio.membresia(p,plan,LocalDate.now(),LocalDate.now().plusMonths(2));
        assertEquals(0,new BigDecimal("10").compareTo(servicio.descuento(p)));
        assertEquals(1,servicio.listar("Membresias").size());
    }
    @Test @DisplayName("Membresia vencida: no concede descuento") void vencida() {
        long p=propietario();
        long plan=((Number)datos.consultar("SELECT id FROM plan_membresia WHERE nombre='VIP'").get(0).get("id")).longValue();
        servicio.membresia(p,plan,LocalDate.now().minusMonths(2),LocalDate.now().minusDays(1));
        assertEquals(0,BigDecimal.ZERO.compareTo(servicio.descuento(p)));
    }
    @Test @DisplayName("Proxy: permite historial clinico a veterinario y lo bloquea a recepcion") void proxy() {
        long m=mascota();
        servicio.consulta(m,vet(),"Control","Sin hallazgos","Regresar en un mes");
        var proxy=new HistorialProtegido(new HistorialReal(datos),sesion);
        assertEquals(1,proxy.consultar(m).size());
        sesion.iniciar("recepcion",Rol.RECEPCION);
        assertThrows(RuntimeException.class,()->proxy.consultar(m));
    }
    @Test @DisplayName("Vacunacion: rechaza proxima dosis anterior a la aplicacion") void vacunas() {
        long m=mascota();
        assertThrows(RuntimeException.class,()->servicio.vacunacion(m,1,vet(),LocalDate.now(),LocalDate.now().minusDays(1),"L1"));
    }
    @Test @DisplayName("Inicializacion: no borra ni duplica los datos existentes") void reinicio() throws Exception {
        propietario();
        new Inicializador(datos).iniciar();
        assertEquals(1,servicio.listar("Propietarios").size());
        assertEquals(3,datos.consultar("SELECT id FROM usuario").size());
    }
    @Test @DisplayName("H2 archivo: conserva los datos al abrir una conexion nueva") void disco(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) {
        String url="jdbc:h2:file:"+dir.resolve("prueba").toAbsolutePath();
        var r=new DatosRepositoryJdbc(new Conexion(url,"sa",""));
        r.ejecutar("CREATE TABLE ejemplo(id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,nombre VARCHAR(40))");
        r.insertar("INSERT INTO ejemplo(nombre) VALUES(?)","Persistente");
        var otro=new DatosRepositoryJdbc(new Conexion(url,"sa",""));
        otro.insertar("INSERT INTO ejemplo(nombre) VALUES(?)","Segunda apertura");
        assertEquals(2,otro.consultar("SELECT nombre FROM ejemplo").size());
        assertEquals("Persistente",otro.consultar("SELECT nombre FROM ejemplo ORDER BY id").get(0).get("nombre"));
    }
}
