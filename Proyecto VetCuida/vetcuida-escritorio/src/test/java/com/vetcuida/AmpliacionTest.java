package com.vetcuida;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.vetcuida.model.*;
import com.vetcuida.service.*;
import com.vetcuida.service.impl.*;
import com.vetcuida.repository.impl.*;
import com.vetcuida.pattern.observer.EventosClinica;
import com.vetcuida.security.*;
import com.vetcuida.config.*;
import java.time.*;
import java.math.BigDecimal;
class AmpliacionTest {
    ClinicaIntegrationTest f;
    PacientesService pacientes;
    OperacionesService ops;
    AdministracionService admin;
    @BeforeEach void iniciar()throws Exception {
        f=new ClinicaIntegrationTest();
        f.iniciar();
        var eventos=new EventosClinica();
        pacientes=new PacientesServiceImpl(new PacientesRepositoryJdbc(f.datos),f.sesion,eventos);
        ops=new OperacionesServiceImpl(f.datos,f.sesion,eventos);
        admin=new AdministracionServiceImpl(f.datos,f.sesion,eventos);
    }
    Propietario propietario(String dni) {
        var p=new Propietario();
        p.setDni(dni);
        p.setNombres("Cliente "+dni);
        p.setTelefono("987654321");
        p.setCorreo("cliente@example.com");
        p.setDireccion("Av. Prueba 123");
        p.setDistrito("Ate");
        p.setId(pacientes.guardar(p));
        return p;
    }
    Mascota mascota(Propietario p) {
        var m=new Mascota();
        m.setPropietarioId(p.getId());
        m.setNombre("Luna");
        m.setEspecie("PERRO");
        m.setNacimiento(LocalDate.now().minusMonths(5));
        m.setNacimientoEstimado(true);
        m.setPeso(new BigDecimal("4.50"));
        m.setSexo("HEMBRA");
        m.setColor("Blanco");
        m.setAlergias("Pendiente de evaluacion");
        m.setId(pacientes.guardar(m));
        return m;
    }
    long cita(long mascota,LocalDateTime fecha) {
        f.servicio.cita(mascota,f.vet(),fecha,"Control");
        return ((Number)f.datos.consultar("SELECT id FROM cita WHERE mascota_id=? ORDER BY id DESC",mascota).get(0).get("id")).longValue();
    }
    long plan(String nombre) {
        return ((Number)f.datos.consultar("SELECT id FROM plan_membresia WHERE nombre=?",nombre).get(0).get("id")).longValue();
    }
    @Test @DisplayName("Propietario: guarda y edita correo, domicilio y distrito sin duplicar")void editarPropietario() {
        var p=propietario("12345678");
        p.setCorreo("nuevo@example.com");
        p.setDireccion("Calle Nueva 456");
        pacientes.guardar(p);
        var leido=pacientes.propietario(p.getId());
        assertEquals("nuevo@example.com",leido.getCorreo());
        assertEquals("Calle Nueva 456",leido.getDireccion());
        assertEquals("Ate",leido.getDistrito());
        assertEquals(1,pacientes.propietarios().size());
    }
    @Test @DisplayName("Correo opcional: acepta vacio y rechaza formato invalido")void correo() {
        var p=propietario("12345678");
        p.setCorreo("sin arroba");
        assertThrows(RuntimeException.class,()->pacientes.guardar(p));
        assertEquals("cliente@example.com",pacientes.propietario(p.getId()).getCorreo());
        p.setCorreo("");
        assertDoesNotThrow(()->pacientes.guardar(p));
    }
    @Test @DisplayName("Edicion de DNI: rechaza el DNI de otro propietario")void dni() {
        var a=propietario("12345678");
        var b=propietario("87654321");
        b.setDni(a.getDni());
        assertThrows(RuntimeException.class,()->pacientes.guardar(b));
    }
    @Test @DisplayName("Mascota: conserva nacimiento estimado, peso y datos adicionales al editar")void editarMascota() {
        var m=mascota(propietario("12345678"));
        m.setNombre("Luna Nueva");
        m.setObservaciones("Rescatada");
        pacientes.guardar(m);
        var leida=pacientes.mascota(m.getId());
        assertEquals(m.getNacimiento(),leida.getNacimiento());
        assertTrue(leida.isNacimientoEstimado());
        assertEquals(0,new BigDecimal("4.50").compareTo(leida.getPeso()));
        assertEquals("Rescatada",leida.getObservaciones());
        assertEquals(1,pacientes.mascotas().size());
    }
    @Test @DisplayName("Nacimiento: rechaza fecha futura sin alterar la fecha guardada")void futuro() {
        var m=mascota(propietario("12345678"));
        var original=m.getNacimiento();
        m.setNacimiento(LocalDate.now().plusDays(1));
        assertThrows(RuntimeException.class,()->pacientes.guardar(m));
        assertEquals(original,pacientes.mascota(m.getId()).getNacimiento());
    }
    @Test @DisplayName("Fecha desconocida: no inventa edad ni permite estimacion sin fecha")void desconocida() {
        var m=mascota(propietario("12345678"));
        m.setNacimiento(null);
        assertThrows(RuntimeException.class,()->pacientes.guardar(m));
        m.setNacimientoEstimado(false);
        pacientes.guardar(m);
        assertNull(pacientes.mascota(m.getId()).getNacimiento());
        assertEquals("No registrada",EdadMascota.describir(null,false,LocalDate.now()));
    }
    @Test @DisplayName("Peso: rechaza valores negativos")void peso() {
        var m=mascota(propietario("12345678"));
        m.setPeso(new BigDecimal("-2"));
        assertThrows(RuntimeException.class,()->pacientes.guardar(m));
    }
    @Test @DisplayName("Edad: calcula meses y anos completos sin clasificacion clinica fija")void edad() {
        assertEquals("Aprox. 5 m, 0 d",EdadMascota.describir(LocalDate.of(2026,6,1),true,LocalDate.of(2026,11,1)));
        assertEquals("2 a, 3 m",EdadMascota.describir(LocalDate.of(2024,8,1),false,LocalDate.of(2026,11,1)));
    }
    @Test @DisplayName("Permisos: veterinario consulta pacientes pero no modifica sus contactos")void permisos() {
        var p=propietario("12345678");
        f.sesion.iniciar("veterinario",Rol.VETERINARIO);
        assertEquals(p.getDni(),pacientes.propietario(p.getId()).getDni());
        assertThrows(RuntimeException.class,()->pacientes.guardar(p));
    }
    @Test @DisplayName("Migracion 003: conserva filas del esquema anterior y se aplica una vez")void migracion()throws Exception {
        var d=new DatosRepositoryJdbc(new Conexion("jdbc:h2:mem:old"+java.util.UUID.randomUUID()+";DB_CLOSE_DELAY=-1","sa",""));
        d.ejecutar("CREATE TABLE propietario(id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,dni VARCHAR(8) NOT NULL UNIQUE,nombres VARCHAR(150) NOT NULL,telefono VARCHAR(20) NOT NULL)");
        long id=d.insertar("INSERT INTO propietario(dni,nombres,telefono) VALUES(?,?,?)","12345678","Anterior","987654321");
        d.ejecutar("CREATE TABLE mascota(id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,propietario_id BIGINT,nombre VARCHAR(80),especie VARCHAR(30),raza VARCHAR(80),nacimiento DATE,peso DECIMAL(8,2))");
        d.insertar("INSERT INTO mascota(propietario_id,nombre,especie) VALUES(?,?,?)",id,"Anterior","GATO");
        new Inicializador(d).iniciar();
        new Inicializador(d).iniciar();
        assertEquals("Anterior",d.consultar("SELECT nombres FROM propietario WHERE id=?",id).get(0).get("nombres"));
        assertEquals(1,d.consultar("SELECT * FROM schema_version WHERE version=3").size());
        d.ejecutar("UPDATE propietario SET correo=? WHERE id=?","migrado@example.com",id);
        assertEquals("migrado@example.com",d.consultar("SELECT correo FROM propietario WHERE id=?",id).get(0).get("correo"));
    }
    @Test @DisplayName("Transaccion JDBC: revierte todas las escrituras cuando falla una operacion")void rollback() {
        assertThrows(RuntimeException.class,()->f.datos.enTransaccion(d-> {
            d.insertar("INSERT INTO propietario(dni,nombres,telefono) VALUES(?,?,?)","12345678","Temporal","987654321");throw new IllegalStateException("Error simulado");
        }
        ));
        assertTrue(f.datos.consultar("SELECT id FROM propietario").isEmpty());
    }
    @Test @DisplayName("Reprogramacion: cambia fecha y exige confirmar nuevamente")void reprogramar() {
        var m=mascota(propietario("12345678"));
        var fecha=LocalDateTime.now().plusDays(1);
        long c=cita(m.getId(),fecha);
        f.servicio.cambiarCita(c,"confirmar");
        ops.reprogramar(c,fecha.plusDays(1));
        assertEquals("PROGRAMADA",f.datos.consultar("SELECT estado FROM cita WHERE id=?",c).get(0).get("estado"));
    }
    @Test @DisplayName("Reprogramacion: rechaza cruce y conserva la fecha anterior")void cruce() {
        var m=mascota(propietario("12345678"));
        var fecha=LocalDateTime.now().plusDays(1).withNano(0);
        long a=cita(m.getId(),fecha);
        cita(m.getId(),fecha.plusHours(2));
        assertThrows(RuntimeException.class,()->ops.reprogramar(a,fecha.plusHours(2)));
        assertEquals(fecha,((java.sql.Timestamp)f.datos.consultar("SELECT fecha FROM cita WHERE id=?",a).get(0).get("fecha")).toLocalDateTime());
    }
    @Test @DisplayName("Atencion: vincula consulta y cita de forma atomica y evita atencion doble")void atender() {
        var m=mascota(propietario("12345678"));
        long c=cita(m.getId(),LocalDateTime.now().plusDays(1));
        assertThrows(RuntimeException.class,()->ops.atender(c,"Normal","Control"));
        f.servicio.cambiarCita(c,"confirmar");
        long consulta=ops.atender(c,"Normal","Control");
        assertEquals(c,((Number)f.datos.consultar("SELECT cita_id FROM consulta_veterinaria WHERE id=?",consulta).get(0).get("cita_id")).longValue());
        assertThrows(RuntimeException.class,()->ops.atender(c,"Otra","Otra"));
        assertEquals(1,f.datos.consultar("SELECT id FROM consulta_veterinaria").size());
    }
    @Test @DisplayName("Tratamientos: guarda seguimiento y rechaza periodo invertido")void tratamiento() {
        var m=mascota(propietario("12345678"));
        f.servicio.consulta(m.getId(),f.vet(),"Control","Normal","Observar");
        long c=((Number)f.servicio.listar("Consultas").get(0).get("id")).longValue();
        ops.tratamiento(c,"Seguimiento",LocalDate.now(),LocalDate.now().plusDays(3));
        assertEquals(1,ops.listar("Tratamientos").size());
        assertThrows(RuntimeException.class,()->ops.tratamiento(c,"Otro",LocalDate.now(),LocalDate.now().minusDays(1)));
    }
    @Test @DisplayName("Presupuesto: conserva detalle y descuento VIP exacto")void presupuesto() {
        var p=propietario("12345678");
        var m=mascota(p);
        f.servicio.membresia(p.getId(),plan("VIP"),LocalDate.now(),LocalDate.now().plusMonths(1));
        long id=ops.guardarPresupuesto(m.getId(),true,true);
        assertEquals(3,f.datos.consultar("SELECT id FROM detalle_presupuesto WHERE presupuesto_id=?",id).size());
        assertEquals(0,new BigDecimal("85.50").compareTo((BigDecimal)f.datos.consultar("SELECT total FROM presupuesto WHERE id=?",id).get(0).get("total")));
    }
    @Test @DisplayName("Presupuesto: un detalle invalido revierte cabecera y detalles")void presupuestoRollback() {
        var m=mascota(propietario("12345678"));
        f.datos.ejecutar("DELETE FROM servicio_veterinario WHERE nombre='Curacion'");
        assertThrows(RuntimeException.class,()->ops.guardarPresupuesto(m.getId(),true,true));
        assertTrue(f.datos.consultar("SELECT id FROM presupuesto").isEmpty());
        assertTrue(f.datos.consultar("SELECT id FROM detalle_presupuesto").isEmpty());
    }
    @Test @DisplayName("Espera: urgencia primero, luego VIP vigente y luego llegada")void espera() {
        var a=propietario("11111111");
        var b=propietario("22222222");
        var c=propietario("33333333");
        var ma=mascota(a);
        var mb=mascota(b);
        var mc=mascota(c);
        f.servicio.membresia(b.getId(),plan("VIP"),LocalDate.now(),LocalDate.now().plusMonths(1));
        long normal=ops.agregarEspera(ma.getId(),false,"Normal"),vip=ops.agregarEspera(mb.getId(),false,"VIP"),urgente=ops.agregarEspera(mc.getId(),true,"Urgente");
        var filas=ops.listar("Espera");
        assertEquals(java.util.List.of(urgente,vip,normal),filas.stream().map(v->((Number)v.get("id")).longValue()).toList());
        assertThrows(RuntimeException.class,()->ops.agregarEspera(mc.getId(),true,"Duplicada"));
        ops.cerrarEspera(urgente);
        assertEquals(2,ops.listar("Espera").size());
    }
    @Test @DisplayName("Administracion: crea veterinario con cuenta y clave verificable")void usuario() {
        char[] clave="ClaveNueva123!".toCharArray();
        long id=admin.crearUsuario("nuevo.vet","Veterinario Nuevo",Rol.VETERINARIO,clave);
        assertEquals(1,f.datos.consultar("SELECT id FROM veterinario WHERE usuario_id=?",id).size());
        f.auth.ingresar("nuevo.vet","ClaveNueva123!".toCharArray());
        assertEquals(Rol.VETERINARIO,f.sesion.rol());
        for(char ch:clave)assertEquals('\0',ch);
    }
    @Test @DisplayName("Cuenta inactiva: no permite iniciar sesion")void inactivo() {
        long id=admin.crearUsuario("nuevo","Cliente",Rol.RECEPCION,"ClaveNueva123!".toCharArray());
        admin.activar(id,false);
        assertThrows(RuntimeException.class,()->f.auth.ingresar("nuevo","ClaveNueva123!".toCharArray()));
        assertNull(f.sesion.rol());
    }
    @Test @DisplayName("Administrador: no permite desactivarse a si mismo")void propiaCuenta() {
        long id=((Number)f.datos.consultar("SELECT id FROM usuario WHERE nombre='admin'").get(0).get("id")).longValue();
        assertThrows(RuntimeException.class,()->admin.activar(id,false));
    }
    @Test @DisplayName("Cambio de clave: requiere la actual y permite autenticar con la nueva")void clave() {
        assertThrows(RuntimeException.class,()->admin.cambiarClave("incorrecta".toCharArray(),"ClaveNueva123!".toCharArray()));
        admin.cambiarClave("VetCuida2026!".toCharArray(),"ClaveNueva123!".toCharArray());
        f.auth.ingresar("admin","ClaveNueva123!".toCharArray());
        assertEquals(Rol.ADMINISTRADOR,f.sesion.rol());
    }
    @Test @DisplayName("Catalogos: agrega vacuna y plan, rechaza descuento superior a 100")void catalogos() {
        admin.vacuna("Triple felina","GATO");
        admin.plan("Plus",new BigDecimal("7.50"),3);
        assertTrue(f.servicio.listar("Vacunas").stream().anyMatch(v->v.get("nombre").equals("Triple felina")));
        assertThrows(RuntimeException.class,()->admin.plan("Invalido",new BigDecimal("101"),1));
    }
    @Test @DisplayName("Privilegios: recepcion no puede crear cuentas ni tratamientos")void privilegios() {
        f.sesion.iniciar("recepcion",Rol.RECEPCION);
        assertThrows(RuntimeException.class,()->admin.crearUsuario("otro","Persona",Rol.ADMINISTRADOR,"ClaveNueva123!".toCharArray()));
        assertThrows(RuntimeException.class,()->ops.tratamiento(1,"Texto",LocalDate.now(),LocalDate.now()));
    }
}
