package com.vetcuida;

import com.vetcuida.model.Rol;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.*;
import com.vetcuida.ui.PanelAtencion;
import com.vetcuida.ui.PanelDocumentos;
import com.vetcuida.ui.component.Formulario;
import com.vetcuida.ui.component.TareasVista;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

class VistasAsincronasTest {
    private static final class LecturasPrueba implements ConsultaDatos {
        private final String modulo;
        private final List<Map<String, Object>> filas;
        private final AtomicInteger llamadas = new AtomicInteger();

        private LecturasPrueba(String nombre, List<Map<String, Object>> datos) {
            modulo = nombre;
            filas = datos;
        }

        public Map<String, Object> resumen() {
            throw new UnsupportedOperationException("La vista no debe solicitar un resumen");
        }

        public List<Map<String, Object>> listar(String nombre) {
            if (!modulo.equals(nombre)) throw new IllegalArgumentException("Modulo inesperado");
            llamadas.incrementAndGet();
            return filas;
        }
    }
    private static List<Component> componentes(Container padre) {
        List<Component> resultado = new ArrayList<>();
        for (Component hijo : padre.getComponents()) {
            resultado.add(hijo);
            if (hijo instanceof Container contenedor) resultado.addAll(componentes(contenedor));
        }
        return resultado;
    }

    static <T> T encontrar(Container padre, Class<T> tipo) {
        return componentes(padre).stream().filter(tipo::isInstance).map(tipo::cast).findFirst().orElseThrow();
    }

    static void esperar(BooleanSupplier condicion) throws Exception {
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(8);
        var cumplida = new AtomicReference<>(false);
        do {
            SwingUtilities.invokeAndWait(() -> cumplida.set(condicion.getAsBoolean()));
            if (cumplida.get()) return;
            Thread.sleep(10);
        } while (System.nanoTime() < limite);
        fail("La vista no recibio el resultado en el plazo previsto");
    }

    static Stream<Arguments> modulosYRoles() {
        return Stream.of("Propietarios", "Mascotas", "Agenda", "Consultas", "Vacunaciones", "Membresias")
                .flatMap(modulo -> Stream.of(Rol.values()).map(rol -> Arguments.of(modulo, rol)));
    }

    @ParameterizedTest @MethodSource("modulosYRoles")
    @DisplayName("Atencion: carga datos, filtra literalmente y muestra las acciones de cada rol")
    void listadoPorRol(String modulo, Rol rol) throws Exception {
        var lecturas = new LecturasPrueba(modulo, List.of(
                Map.of("id", 7L, "nombre", "Luna [VIP]", "nombres", "Luna [VIP]", "mascota", "Luna [VIP]", "propietario", "Luna [VIP]"),
                Map.of("id", 8L, "nombre", "Sol", "nombres", "Sol", "mascota", "Sol", "propietario", "Sol")));
        Sesion sesion = new Sesion();
        sesion.iniciar("Prueba", rol);
        JPanel contenido = new JPanel(new BorderLayout());
        JPanel superior = new JPanel(new BorderLayout());
        SwingUtilities.invokeAndWait(() -> new PanelAtencion(lecturas,
                null, null, null, null, sesion, null, null, contenido,
                new TareasVista(contenido, () -> 1)).listado(modulo, superior));
        esperar(() -> encontrar(contenido, JTable.class).getRowCount() == 2);
        SwingUtilities.invokeAndWait(() -> {
            JTable tabla = encontrar(contenido, JTable.class);
            assertEquals(7L, tabla.getValueAt(0, 0));
            assertFalse(tabla.isCellEditable(0, 0));
            JTextField filtro = encontrar(contenido, JTextField.class);
            filtro.setText("[vip]");
            assertEquals(1, tabla.getRowCount(), "Busqueda literal sin distinguir mayusculas");
            assertEquals(7L, tabla.getValueAt(0, 0));
            filtro.setText("No existe");
            assertEquals(0, tabla.getRowCount());
            filtro.setText("");
            assertEquals(2, tabla.getRowCount());
            List<String> botones = componentes(superior).stream().filter(JButton.class::isInstance)
                    .map(JButton.class::cast).map(JButton::getText).toList();
            boolean registro = List.of("Consultas", "Vacunaciones").contains(modulo) || rol != Rol.VETERINARIO;
            assertEquals(registro, botones.contains(modulo.equals("Membresias") ? "Asignar / renovar" : "Registrar"));
            if (modulo.equals("Agenda")) {
                assertEquals(rol != Rol.VETERINARIO, botones.contains("confirmar"));
                assertEquals(rol != Rol.VETERINARIO, botones.contains("cancelar"));
                assertEquals(rol != Rol.RECEPCION, botones.contains("atender"));
                assertEquals(rol != Rol.VETERINARIO, botones.contains("Reprogramar"));
            }
            if (modulo.equals("Mascotas")) assertEquals(rol != Rol.RECEPCION, botones.contains("Ver historial"));
        });
        assertEquals(1, lecturas.llamadas.get());
    }

    @Test @DisplayName("Documentos: carga pacientes y ofrece ficha, constancia y ambos formatos")
    void documentos() throws Exception {
        var lecturas = new LecturasPrueba("Mascotas", List.of(Map.of("id", 3L, "nombre", "Luna", "propietario", "Ana")));
        JPanel contenido = new JPanel(new BorderLayout());
        SwingUtilities.invokeAndWait(() -> new PanelDocumentos(lecturas,
                null, null, contenido, new TareasVista(contenido, () -> 1)).mostrar());
        esperar(() -> encontrar(contenido, JComboBox.class).getItemCount() == 1);
        SwingUtilities.invokeAndWait(() -> {
            List<JComboBox> combos = componentes(contenido).stream().filter(JComboBox.class::isInstance).map(JComboBox.class::cast).toList();
            assertEquals("Luna - Ana", combos.get(0).getSelectedItem().toString());
            assertEquals("Constancia de atencion", combos.get(1).getItemAt(1));
            assertEquals("HTML", combos.get(2).getItemAt(1));
            List<String> acciones = componentes(contenido).stream().filter(JButton.class::isInstance)
                    .map(JButton.class::cast).map(JButton::getText).toList();
            assertTrue(acciones.containsAll(List.of("Vista previa", "Exportar documento", "Imprimir")));
        });
        assertEquals(1, lecturas.llamadas.get());
    }

    @Test @DisplayName("Formularios: vincula la seleccion con su ID y valida importes y fechas")
    void controlesFormulario() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Formulario formulario = new Formulario();
            var lista = formulario.elegir("Paciente", List.of(Map.of("id", 11L, "nombre", "Luna"), Map.of("id", 22L, "mascota", "Sol")));
            lista.setSelectedIndex(1);
            assertEquals(22, Formulario.id(lista));
            assertEquals("#22 - Sol", lista.getSelectedItem().toString());
            assertThrows(com.vetcuida.exception.ReglaNegocioException.class,
                    () -> Formulario.id(formulario.elegir("Vacio", List.of())));
            var importe = formulario.texto("Precio");
            assertNull(Formulario.decimal(importe));
            importe.setText(" 25,50 ");
            assertEquals(new BigDecimal("25.50"), Formulario.decimal(importe));
            importe.setText("abc");
            assertThrows(NumberFormatException.class, () -> Formulario.decimal(importe));
            assertTrue(formulario.largo("Notas").getLineWrap());
            LocalDate fecha = LocalDate.of(2026, 12, 3);
            assertEquals(fecha, formulario.fecha("Fecha", fecha).fecha());
            assertEquals("", formulario.fecha("Opcional", null).campo().getText());
        });
    }

    @Test @DisplayName("Tareas de vista: ejecuta trabajo fuera del EDT y entrega resultados dentro del EDT")
    void hiloCorrecto() throws Exception {
        CountDownLatch terminado = new CountDownLatch(1);
        AtomicReference<String> recibido = new AtomicReference<>();
        AtomicReference<Boolean> fondoEnEdt = new AtomicReference<>();
        AtomicReference<Boolean> resultadoEnEdt = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> new TareasVista(new JPanel(), () -> 1).ejecutar(() -> {
            fondoEnEdt.set(SwingUtilities.isEventDispatchThread());
            return "Resultado";
        }, valor -> {
            recibido.set(valor);
            resultadoEnEdt.set(SwingUtilities.isEventDispatchThread());
            terminado.countDown();
        }, terminado::countDown));
        assertTrue(terminado.await(8, TimeUnit.SECONDS));
        assertEquals("Resultado", recibido.get());
        assertEquals(Boolean.FALSE, fondoEnEdt.get());
        assertEquals(Boolean.TRUE, resultadoEnEdt.get());
    }

    @ParameterizedTest @org.junit.jupiter.params.provider.ValueSource(booleans = {false, true})
    @DisplayName("Navegacion: descarta tanto respuestas como errores de una vista que ya se abandono")
    void descartaRespuestaAntigua(boolean falla) throws Exception {
        CountDownLatch liberar = new CountDownLatch(1);
        CountDownLatch comprobada = new CountDownLatch(1);
        AtomicInteger version = new AtomicInteger(1);
        AtomicInteger lecturas = new AtomicInteger();
        AtomicInteger callbacks = new AtomicInteger();
        SwingUtilities.invokeAndWait(() -> new TareasVista(new JPanel(), () -> {
            int actual = version.get();
            if (lecturas.incrementAndGet() == 2) comprobada.countDown();
            return actual;
        }).ejecutar(() -> {
            if (!liberar.await(8, TimeUnit.SECONDS)) throw new IllegalStateException("Tiempo agotado");
            if (falla) throw new IllegalArgumentException("Respuesta antigua");
            return "Antiguo";
        }, valor -> callbacks.incrementAndGet(), callbacks::incrementAndGet));
        version.incrementAndGet();
        liberar.countDown();
        assertTrue(comprobada.await(8, TimeUnit.SECONDS));
        SwingUtilities.invokeAndWait(() -> assertEquals(0, callbacks.get()));
    }
}
