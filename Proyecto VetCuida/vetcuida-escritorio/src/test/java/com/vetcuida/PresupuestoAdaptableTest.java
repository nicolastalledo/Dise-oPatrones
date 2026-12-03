package com.vetcuida;

import com.vetcuida.dto.Cotizacion;
import com.vetcuida.ui.PanelPresupuestos;
import com.vetcuida.ui.component.VistasAdaptables;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PresupuestoAdaptableTest {
    private void distribuir(Container padre) {
        padre.doLayout();
        for (Component hijo : padre.getComponents()) if (hijo instanceof Container c) distribuir(c);
    }

    private List<Component> componentes(Container padre) {
        List<Component> resultado = new ArrayList<>();
        for (Component hijo : padre.getComponents()) {
            resultado.add(hijo);
            if (hijo instanceof Container c) resultado.addAll(componentes(c));
        }
        return resultado;
    }

    @Test @DisplayName("Presupuesto: seleccion, adicionales y botones accesibles al restaurar la ventana")
    void controlesEnVentanaRestaurada() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = new PanelPresupuestos();
            panel.cargarMascotas(List.of(Map.of("id", 7L, "nombre", "Luna", "propietario", "Ana")));
            for (Dimension tamano : List.of(new Dimension(480, 360), new Dimension(640, 440), new Dimension(1100, 620))) {
                panel.setSize(tamano);
                for (int i = 0; i < 3; i++) distribuir(panel);
                for (Component control : componentes(panel)) {
                    if (!(control instanceof JCheckBox) && !(control instanceof JButton b
                            && List.of("Calcular", "Guardar presupuesto").contains(b.getText()))) continue;
                    Rectangle limites = SwingUtilities.convertRectangle(control.getParent(), control.getBounds(), panel);
                    assertTrue(control.getHeight() > 0 && control.getWidth() > 0);
                    assertTrue(new Rectangle(tamano).contains(limites), control + " recortado en " + tamano);
                }
            }
        });
    }

    @Test @DisplayName("Presupuesto: las acciones reciben mascota y adicionales; guardar se bloquea durante la operacion")
    void conservaSeleccionYAcciones() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = new PanelPresupuestos();
            var seleccion = new AtomicReference<PanelPresupuestos.Seleccion>();
            panel.acciones(seleccion::set, seleccion::set);
            var controles = componentes(panel);
            var calcular = (JButton) controles.stream().filter(c -> c instanceof JButton b && b.getText().equals("Calcular")).findFirst().orElseThrow();
            var guardar = (JButton) controles.stream().filter(c -> c instanceof JButton b && b.getText().equals("Guardar presupuesto")).findFirst().orElseThrow();
            assertFalse(calcular.isEnabled());
            assertFalse(guardar.isEnabled());
            panel.cargarMascotas(List.of(Map.of("id", 7L, "nombre", "Luna", "propietario", "Ana")));
            controles.stream().filter(c -> c instanceof JCheckBox).forEach(c -> ((JCheckBox)c).doClick());
            calcular.doClick();
            assertEquals(new PanelPresupuestos.Seleccion(7, true, true), seleccion.get());
            panel.mostrarCotizacion(new Cotizacion("Consulta + adicionales", new BigDecimal("95.00"), new BigDecimal("10"), new BigDecimal("85.50")));
            assertTrue(controles.stream().anyMatch(c -> c instanceof JTextArea t && t.getText().contains("85.50")));
            panel.guardando(true);
            assertFalse(guardar.isEnabled());
            panel.guardando(false);
            guardar.doClick();
            assertEquals(7L, seleccion.get().mascota());
        });
    }

    @Test @DisplayName("Vistas altas: el desplazamiento conserva todos los campos sin exigir maximizar")
    void contenidoAltoDesplazable() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JPanel formulario = new JPanel(new java.awt.GridLayout(0, 1));
            for (int i = 0; i < 30; i++) formulario.add(new JLabel("Campo " + i));
            var scroll = VistasAdaptables.desplazar(formulario);
            scroll.setSize(480, 240);
            for (int i = 0; i < 3; i++) distribuir(scroll);
            assertTrue(scroll.getVerticalScrollBar().isVisible());
            assertEquals(scroll.getViewport().getExtentSize().width, scroll.getViewport().getView().getWidth());
            scroll.getViewport().setViewPosition(new java.awt.Point(0, 10000));
            assertTrue(scroll.getViewport().getViewPosition().y > 0);
        });
    }
}
