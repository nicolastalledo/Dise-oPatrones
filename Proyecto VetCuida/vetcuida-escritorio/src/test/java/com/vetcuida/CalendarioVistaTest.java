package com.vetcuida;
import com.vetcuida.ui.component.CampoFecha;
import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
class CalendarioVistaTest {
    private List<Component> componentes(Container c) {
        List<Component> lista=new ArrayList<>();
        for(Component x:c.getComponents()) {
            lista.add(x);
            if(x instanceof Container hijo)lista.addAll(componentes(hijo));
        }
        return lista;
    }
    private JButton boton(Container p,String nombre) {
        return componentes(p).stream().filter(c->c instanceof JButton b&&(b.getText().equals(nombre)||nombre.equals(b.getAccessibleContext().getAccessibleName()))).map(c->(JButton)c).findFirst().orElseThrow();
    }
    @Test @DisplayName("Vista calendario: seleccionar mes, ano y dia actualiza el campo editable")void elegir()throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            var campo=new CampoFecha("2026-11-22",false);var cerrado=new java.util.concurrent.atomic.AtomicBoolean();JPanel p=campo.crearVistaCalendario(()->cerrado.set(true));for(Component c:componentes(p)) {
                if(c instanceof JComboBox<?> mes)mes.setSelectedIndex(1);if(c instanceof JSpinner ano)ano.setValue(2024);
            }
            boton(p,"2024-02-29").doClick();assertEquals("2024-02-29",campo.campo().getText());assertTrue(cerrado.get());
        }
        );
    }
    @Test @DisplayName("Vista calendario: Cancelar conserva el texto manual sin sobrescribirlo")void cancelar()throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            var campo=new CampoFecha("texto pendiente",false);JPanel p=campo.crearVistaCalendario(()-> {
            }
            );boton(p,"Cancelar").doClick();assertEquals("texto pendiente",campo.campo().getText());
        }
        );
    }
    @Test @DisplayName("Vista calendario con hora: utiliza horas y minutos seleccionados")void hora()throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            var campo=new CampoFecha("2026-11-22 09:00",true);JPanel p=campo.crearVistaCalendario(()-> {
            }
            );for(Component c:componentes(p))if(c instanceof JSpinner s) {
                String n=s.getAccessibleContext().getAccessibleName();if("Hora".equals(n))s.setValue(16);if("Minutos".equals(n))s.setValue(30);
            }
            boton(p,"2026-11-23").doClick();assertEquals("2026-11-23 16:30",campo.campo().getText());
        }
        );
    }
    @Test @DisplayName("Calendario: renderiza el componente para revisar distribucion")void renderizar()throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            try {
                var campo=new CampoFecha("2024-02-29 15:45",true);JPanel p=campo.crearVistaCalendario(()-> {
                }
                );p.setSize(p.getPreferredSize());layout(p);var imagen=new java.awt.image.BufferedImage(p.getWidth(),p.getHeight(),java.awt.image.BufferedImage.TYPE_INT_RGB);Graphics2D g=imagen.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,p.getWidth(),p.getHeight());p.printAll(g);g.dispose();var ruta=java.nio.file.Path.of("target/qa/calendario.png");java.nio.file.Files.createDirectories(ruta.getParent());javax.imageio.ImageIO.write(imagen,"png",ruta.toFile());assertTrue(p.getWidth()>250);
            }
            catch(Exception e) {
                throw new RuntimeException(e);
            }
        }
        );
    }
    private void layout(Container c) {
        c.doLayout();
        for(Component x:c.getComponents())if(x instanceof Container hijo)layout(hijo);
    }
}
