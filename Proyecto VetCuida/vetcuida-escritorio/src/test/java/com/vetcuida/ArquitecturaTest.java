package com.vetcuida;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArquitecturaTest {
    private static final Pattern PALABRAS = Pattern.compile("[A-Za-z_]+");

    /** Recorre cada palabra una vez, sin busquedas con retroceso sobre el texto. */
    private boolean contieneSql(String fuente) {
        var palabras = PALABRAS.matcher(fuente);
        boolean seleccion = false;
        boolean actualizacion = false;
        String anterior = "";
        while (palabras.find()) {
            String palabra = palabras.group().toUpperCase(Locale.ROOT);
            if ((seleccion && palabra.equals("FROM"))
                    || (actualizacion && palabra.equals("SET"))
                    || (anterior.equals("INSERT") && palabra.equals("INTO"))
                    || (anterior.equals("DELETE") && palabra.equals("FROM"))) {
                return true;
            }
            seleccion |= palabra.equals("SELECT");
            actualizacion |= palabra.equals("UPDATE");
            anterior = palabra;
        }
        return false;
    }

    @Test
    @DisplayName("SRP: las vistas no contienen consultas SQL ni dependen de JDBC")
    void vistasSinSql() throws Exception {
        try (var archivos = Files.walk(Path.of("src/main/java/com/vetcuida/ui"))) {
            for (Path archivo : archivos.filter(f -> f.toString().endsWith(".java")).toList()) {
                String fuente = Files.readString(archivo);
                assertFalse(fuente.contains("import java.sql"), archivo.toString());
                assertFalse(contieneSql(fuente), archivo.toString());
            }
        }
    }

    @Test
    @DisplayName("Detector de arquitectura: conserva SELECT, INSERT, UPDATE y DELETE")
    void detectorSql() {
        for (String sql : List.of("SELECT id FROM mascota", "insert\ninto usuario",
                "UPDATE mascota SET nombre=?", "DELETE FROM cita")) {
            assertTrue(contieneSql(sql), sql);
        }
        assertFalse(contieneSql("menu.selectOption(); tabla.setRowHeight(32);"));
    }

    @Test
    @DisplayName("ISP: Command depende de Agenda, no de una interfaz general de clinica")
    void comando() {
        var campo = Arrays.stream(com.vetcuida.pattern.command.CambiarCita.class.getDeclaredFields())
                .filter(f -> f.getName().equals("servicio")).findFirst().orElseThrow();
        assertEquals(com.vetcuida.service.AgendaService.class, campo.getType());
    }

    @Test
    @DisplayName("DIP: Proxy y documentos reciben abstracciones del historial")
    void proxy() {
        assertTrue(Arrays.stream(com.vetcuida.pattern.proxy.HistorialProtegido.class.getDeclaredFields())
                .filter(f -> f.getName().equals("real")).allMatch(f -> f.getType().isInterface()));
        assertTrue(Arrays.stream(com.vetcuida.service.impl.DocumentosServiceImpl.class.getDeclaredFields())
                .allMatch(f -> f.getType().isInterface()));
    }

    @Test
    @DisplayName("SRP e ISP: interfaces agregadas antiguas no forman parte del codigo de produccion")
    void sinFachadas() {
        for (String nombre : List.of("ClinicaService", "OperacionesService",
                "SeguimientoService", "AdministracionService")) {
            assertFalse(Files.exists(Path.of("src/main/java/com/vetcuida/service/" + nombre + ".java")));
        }
    }

    @Test
    @DisplayName("DIP: los servicios publican mediante el puerto de eventos")
    void eventos() {
        for (Class<?> clase : List.of(com.vetcuida.service.impl.AgendaServiceImpl.class,
                com.vetcuida.service.impl.PacientesServiceImpl.class,
                com.vetcuida.service.impl.RecetasServiceImpl.class,
                com.vetcuida.service.impl.PresupuestosServiceImpl.class)) {
            var campo = Arrays.stream(clase.getDeclaredFields())
                    .filter(f -> f.getName().equals("eventos")).findFirst().orElseThrow();
            assertEquals(com.vetcuida.pattern.observer.PublicadorEventos.class, campo.getType());
        }
    }
}
