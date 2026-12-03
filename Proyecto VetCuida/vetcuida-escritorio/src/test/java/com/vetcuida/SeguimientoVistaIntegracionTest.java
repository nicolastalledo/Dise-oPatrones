package com.vetcuida;

import com.vetcuida.pattern.observer.EventosClinica;
import com.vetcuida.repository.impl.CatalogoLecturasJdbc;
import com.vetcuida.repository.impl.SeguimientoRepositoryJdbc;
import com.vetcuida.service.impl.ConsultaDatosImpl;
import com.vetcuida.service.impl.SeguimientoPacienteServiceImpl;
import com.vetcuida.ui.PanelSeguimiento;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.SortOrder;
import javax.swing.RowSorter;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SeguimientoVistaIntegracionTest {
    private static JButton boton(Container padre, String texto) {
        for (Component hijo : padre.getComponents()) {
            if (hijo instanceof JButton candidato && texto.equals(candidato.getText())) return candidato;
            if (hijo instanceof Container contenedor) {
                JButton encontrado = boton(contenedor, texto);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }

    @Test @DisplayName("Seguimientos: ordenar y marcar una fila atiende el ID seleccionado y refresca la vista")
    void atenderFilaOrdenada() throws Exception {
        var fixture = new ClinicaIntegrationTest();
        fixture.iniciar();
        long mascota = fixture.mascota();
        var servicio = new SeguimientoPacienteServiceImpl(new SeguimientoRepositoryJdbc(fixture.datos), fixture.sesion, new EventosClinica());
        long primero = servicio.recordatorio(mascota, "Zeta", LocalDate.now().plusDays(1));
        long segundo = servicio.recordatorio(mascota, "Alfa", LocalDate.now().plusDays(2));
        var lecturas = new ConsultaDatosImpl(new CatalogoLecturasJdbc(fixture.datos), fixture.sesion);
        var panel = new AtomicReference<PanelSeguimiento>();
        SwingUtilities.invokeAndWait(() -> panel.set(new PanelSeguimiento(servicio, lecturas, false)));
        VistasAsincronasTest.esperar(() -> VistasAsincronasTest.encontrar(panel.get(), JTable.class).getRowCount() == 2);
        SwingUtilities.invokeAndWait(() -> {
            JTable tabla = VistasAsincronasTest.encontrar(panel.get(), JTable.class);
            assertFalse(tabla.isCellEditable(0, 0));
            tabla.getRowSorter().setSortKeys(java.util.List.of(new RowSorter.SortKey(2, SortOrder.ASCENDING)));
            assertEquals(segundo, tabla.getValueAt(0, 0));
            tabla.setRowSelectionInterval(0, 0);
            JButton atender = boton(panel.get(), "Marcar atendido");
            assertNotNull(atender);
            atender.doClick();
        });
        VistasAsincronasTest.esperar(() -> {
            JTable tabla = VistasAsincronasTest.encontrar(panel.get(), JTable.class);
            for (int fila = 0; fila < tabla.getRowCount(); fila++) {
                if (Long.valueOf(segundo).equals(tabla.getValueAt(fila, 0))) {
                    return Boolean.TRUE.equals(tabla.getValueAt(fila, 4));
                }
            }
            return false;
        });
        var filas = servicio.recordatorios();
        assertTrue(filas.stream().filter(f -> f.getId() == segundo).findFirst().orElseThrow().isAtendido());
        assertFalse(filas.stream().filter(f -> f.getId() == primero).findFirst().orElseThrow().isAtendido());
    }

    @Test @DisplayName("Diagnosticos: la tabla muestra el registro adicional y actualizar incorpora nuevas entradas")
    void diagnosticosActualizados() throws Exception {
        var fixture = new ClinicaIntegrationTest();
        fixture.iniciar();
        long mascota = fixture.mascota();
        fixture.servicio.consulta(mascota, fixture.vet(), "Control", "Original", "Seguimiento");
        long consulta = ((Number) fixture.datos.consultar("SELECT id FROM consulta_veterinaria").get(0).get("id")).longValue();
        var servicio = new SeguimientoPacienteServiceImpl(new SeguimientoRepositoryJdbc(fixture.datos), fixture.sesion, new EventosClinica());
        long id = servicio.diagnostico(consulta, "Adicional", "COD-1");
        var lecturas = new ConsultaDatosImpl(new CatalogoLecturasJdbc(fixture.datos), fixture.sesion);
        var panel = new AtomicReference<PanelSeguimiento>();
        SwingUtilities.invokeAndWait(() -> panel.set(new PanelSeguimiento(servicio, lecturas, true)));
        VistasAsincronasTest.esperar(() -> VistasAsincronasTest.encontrar(panel.get(), JTable.class).getRowCount() == 1);
        SwingUtilities.invokeAndWait(() -> {
            JTable tabla = VistasAsincronasTest.encontrar(panel.get(), JTable.class);
            assertEquals(4, tabla.getColumnCount());
            assertEquals(id, tabla.getValueAt(0, 0));
            assertEquals("Adicional", tabla.getValueAt(0, 2));
            assertEquals("COD-1", tabla.getValueAt(0, 3));
            assertNull(boton(panel.get(), "Marcar atendido"));
        });
        servicio.diagnostico(consulta, "Nueva observacion", null);
        SwingUtilities.invokeAndWait(() -> boton(panel.get(), "Actualizar").doClick());
        VistasAsincronasTest.esperar(() -> VistasAsincronasTest.encontrar(panel.get(), JTable.class).getRowCount() == 2);
        assertEquals("Original", fixture.datos.consultar("SELECT diagnostico FROM consulta_veterinaria WHERE id=?", consulta).get(0).get("diagnostico"));
    }
}
