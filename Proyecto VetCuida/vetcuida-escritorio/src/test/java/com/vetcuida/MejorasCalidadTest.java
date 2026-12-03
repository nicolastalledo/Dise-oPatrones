package com.vetcuida;
import com.vetcuida.config.*;
import com.vetcuida.repository.impl.*;
import com.vetcuida.security.*;
import com.vetcuida.service.*;
import com.vetcuida.service.impl.*;
import com.vetcuida.model.*;
import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.pattern.observer.EventosClinica;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class MejorasCalidadTest {
    private DatosRepositoryJdbc base() {
        return new DatosRepositoryJdbc(new Conexion("jdbc:h2:mem:"+java.util.UUID.randomUUID()+";DB_CLOSE_DELAY=-1","sa",""));
    }
    @Test @DisplayName("Inicio normal: crea solo admin y bloquea operaciones hasta cambiar la clave temporal")
    void cambioObligatorio() throws Exception {
        var datos=base();new Inicializador(datos,false,"Temporal123!").iniciar();
        assertEquals(1,datos.consultar("SELECT id FROM usuario").size());
        var sesion=new Sesion();var auth=new AutenticacionService(datos,sesion);
        auth.ingresar("admin","Temporal123!".toCharArray());
        assertTrue(sesion.requiereCambioClave());
        assertThrows(ReglaNegocioException.class,()->sesion.exigir(Rol.ADMINISTRADOR));
        var usuarios=new UsuariosServiceImpl(datos,sesion,new EventosClinica());
        assertThrows(ReglaNegocioException.class,()->usuarios.cambiarClave("Temporal123!".toCharArray(),"Temporal123!".toCharArray()));
        assertTrue(sesion.requiereCambioClave());
        usuarios.cambiarClave("Temporal123!".toCharArray(),"Personal456!".toCharArray());
        assertFalse(sesion.requiereCambioClave());
        assertDoesNotThrow(()->sesion.exigir(Rol.ADMINISTRADOR));
        auth.ingresar("admin","Personal456!".toCharArray());
        assertFalse(sesion.requiereCambioClave());
        assertThrows(ReglaNegocioException.class,()->auth.ingresar("admin","Temporal123!".toCharArray()));
    }
    @Test @DisplayName("Usuarios nuevos: clave temporal exige cambio; demo solo se crea cuando se solicita")
    void cuentasNuevas() throws Exception {
        var datos=base();new Inicializador(datos,true,"").iniciar();
        assertEquals(3,datos.consultar("SELECT id FROM usuario").size());
        var sesion=new Sesion();var auth=new AutenticacionService(datos,sesion);
        auth.ingresar("admin","VetCuida2026!".toCharArray());
        assertFalse(sesion.requiereCambioClave());
        new UsuariosServiceImpl(datos,sesion,new EventosClinica()).crearUsuario("nuevo","Nuevo usuario",Rol.RECEPCION,"Temporal123!".toCharArray());
        auth.ingresar("nuevo","Temporal123!".toCharArray());
        assertTrue(sesion.requiereCambioClave());
        assertThrows(ReglaNegocioException.class,sesion::exigirRecepcion);
    }
    @Test @DisplayName("Migracion de claves: conserva registros y es repetible")
    void migracion() throws Exception {
        var datos=base();new Inicializador(datos,true,"").iniciar();
        datos.ejecutar("DELETE FROM schema_version WHERE version=5");
        Migraciones.aplicar(datos);Migraciones.aplicar(datos);
        assertEquals(3,datos.consultar("SELECT id FROM usuario").size());
        assertEquals(1,datos.consultar("SELECT version FROM schema_version WHERE version=5").size());
    }
    @Test @DisplayName("Agenda: enum acepta acciones conocidas y rechaza entradas ajenas al contrato")
    void acciones() {
        assertEquals(AccionCita.CONFIRMAR,AccionCita.interpretar(" confirmar "));
        assertThrows(ReglaNegocioException.class,()->AccionCita.interpretar("borrar"));
        assertThrows(ReglaNegocioException.class,()->AccionCita.interpretar(null));
    }
    @Test @DisplayName("Actualizacion: migra una cuenta antigua sin borrar datos ni reemplazar su clave")
    void cuentaAntigua() throws Exception {
        var datos=base();
        try(var in=getClass().getResourceAsStream("/schema.sql")) {
            for(String sql:new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).split(";"))if(!sql.isBlank())datos.ejecutar(sql);
        }
        String hash=Claves.crear("Anterior123!".toCharArray());
        long id=datos.insertar("INSERT INTO usuario(nombre,clave_hash,rol) VALUES(?,?,?)","antiguo",hash,"ADMINISTRADOR");
        new Inicializador(datos,false,"").iniciar();
        assertEquals(id,((Number)datos.consultar("SELECT id FROM usuario").get(0).get("id")).longValue());
        assertEquals(hash,datos.consultar("SELECT clave_hash FROM usuario").get(0).get("clave_hash"));
        var sesion=new Sesion();new AutenticacionService(datos,sesion).ingresar("antiguo","Anterior123!".toCharArray());
        assertTrue(sesion.requiereCambioClave());
    }
    @Test @DisplayName("Catalogo SQL cerrado: impide inyectar identificadores de tablas")
    void tablas() {
        assertEquals("SELECT id FROM mascota WHERE id=?",com.vetcuida.repository.ConsultasRegistro.porId("mascota",false));
        assertThrows(IllegalArgumentException.class,()->com.vetcuida.repository.ConsultasRegistro.porId("mascota; DROP TABLE usuario",true));
    }
    @Test @DisplayName("Errores: conserva reglas de negocio y clasifica restricciones sin mostrar SQL")
    void errores() {
        var error=new IllegalStateException("SQL interno",new java.sql.SQLException("detalle privado","23505"));
        assertEquals("Ya existe un registro con esos datos unicos.",com.vetcuida.ui.component.ErroresPresentacion.mensaje(error));
        assertEquals("Dato obligatorio",com.vetcuida.ui.component.ErroresPresentacion.mensaje(new ReglaNegocioException("Dato obligatorio")));
        assertEquals("Revise los valores numericos ingresados.",com.vetcuida.ui.component.ErroresPresentacion.mensaje(new NumberFormatException("interno")));
    }
}
