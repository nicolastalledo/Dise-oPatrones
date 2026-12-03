package com.vetcuida;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.Propietario;
import com.vetcuida.pattern.observer.EventosClinica;
import com.vetcuida.repository.impl.PacientesRepositoryJdbc;
import com.vetcuida.security.Claves;
import com.vetcuida.service.impl.PacientesServiceImpl;
import com.vetcuida.validation.Validaciones;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CorreccionesSonarTest {
    @Test
    @DisplayName("Claves: reutilizar el generador conserva una sal distinta y verifica ambas claves")
    void salesIndependientes() {
        String primera = Claves.crear("Clave de prueba 123!".toCharArray());
        String segunda = Claves.crear("Clave de prueba 123!".toCharArray());
        assertNotEquals(primera.substring(0, primera.indexOf(':')),
                segunda.substring(0, segunda.indexOf(':')));
        assertTrue(Claves.coincide("Clave de prueba 123!".toCharArray(), primera));
        assertTrue(Claves.coincide("Clave de prueba 123!".toCharArray(), segunda));
        assertFalse(Claves.coincide("Otra clave".toCharArray(), primera));
    }

    @Test
    @DisplayName("Correo: admite direcciones habituales y rechaza separadores y espacios invalidos")
    void sintaxisCorreo() {
        for (String correo : List.of("david@example.com", "nombre.apellido+vet@sub.example.pe")) {
            assertTrue(Validaciones.correoValido(correo), correo);
        }
        for (String correo : List.of("", "sin-arroba", "@example.com", "a@@b.com",
                "a@.com", "a@example.", "a b@example.com", "a@exam\tple.com")) {
            assertFalse(Validaciones.correoValido(correo), correo);
        }
        assertFalse(Validaciones.correoValido(null));
    }

    @Test
    @DisplayName("Correo: procesa entradas largas sin retroceso de expresiones regulares")
    void correoLargo() {
        assertFalse(Validaciones.correoValido("a".repeat(100_000)));
        assertFalse(Validaciones.correoValido("a@" + "dominio.".repeat(10_000)));
    }

    @Test
    @DisplayName("Propietarios: conserva correo opcional y rechaza un correo invalido antes de guardar")
    void correoPersistente() throws Exception {
        var fixture = new ClinicaIntegrationTest();
        fixture.iniciar();
        var servicio = new PacientesServiceImpl(new PacientesRepositoryJdbc(fixture.datos),
                fixture.sesion, new EventosClinica());
        var propietario = new Propietario();
        propietario.setDni("87654321");
        propietario.setNombres("Cliente de prueba");
        propietario.setTelefono("987654321");
        propietario.setCorreo("cliente+vet@example.pe");
        long id = servicio.guardar(propietario);
        assertEquals("cliente+vet@example.pe", servicio.propietario(id).getCorreo());
        var edicion = servicio.propietario(id);
        edicion.setCorreo("a@@example.pe");
        assertThrows(ReglaNegocioException.class, () -> servicio.guardar(edicion));
        assertEquals("cliente+vet@example.pe", servicio.propietario(id).getCorreo());
        edicion.setCorreo("");
        servicio.guardar(edicion);
        assertEquals("", servicio.propietario(id).getCorreo());
    }
}
