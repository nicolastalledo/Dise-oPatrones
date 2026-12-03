package com.vetcuida.ui;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.service.ConsultaDatos;
import com.vetcuida.service.DocumentosService;
import com.vetcuida.ui.component.Formulario;
import com.vetcuida.ui.component.TareasVista;
import com.vetcuida.ui.component.VistasAdaptables;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import lombok.RequiredArgsConstructor;

/**
 * Patient documents, preview, export and print.
 */
@RequiredArgsConstructor
public final class PanelDocumentos {

    /**
     * Valor de dimension texto 60.
     */
    private static final int DIMENSION_TEXTO_60 = 60;

    /**
     * Valor de dimension texto 20.
     */
    private static final int DIMENSION_TEXTO_20 = 20;

    /**
     * Valor de tamano fuente 10.
     */
    private static final int TAMANO_FUENTE_10 = 10;

    /**
     * Valor de espacio layout 12.
     */
    private static final int ESPACIO_LAYOUT_12 = 12;

    /**
     * Valor de espacio layout 10.
     */
    private static final int ESPACIO_LAYOUT_10 = 10;

    /**
     * Valor de componente rgb 112.
     */
    private static final int COMPONENTE_RGB_112 = 112;

    /**
     * Valor de componente rgb 128.
     */
    private static final int COMPONENTE_RGB_128 = 128;

    /**
     * Valor de componente rgb 24.
     */
    private static final int COMPONENTE_RGB_24 = 24;

    /**
     * Servicio.
     */
    private final ConsultaDatos servicio;

    /**
     * Documentos service.
     */
    private final DocumentosService documentosService;

    /**
     * Ventana propietaria de los dialogos.
     */
    private final JFrame ventana;

    /**
     * Contenedor del modulo seleccionado.
     */
    private final JPanel contenido;

    /**
     * Ejecutor asincrono que descarta resultados de vistas anteriores.
     */
    private final TareasVista tareas;

    /**
     * Verde.
     */
    private final Color verde = new Color(COMPONENTE_RGB_24,
            COMPONENTE_RGB_128, COMPONENTE_RGB_112);

    /**
     *  Ejecuta la operacion de mostrar.
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void mostrar() {
        JPanel p = new JPanel(new GridLayout(0, 1, ESPACIO_LAYOUT_10,
                ESPACIO_LAYOUT_12));
        p.setOpaque(false);
        p.add(new JLabel("Ficha del paciente o " + "constancia de la "
                + "ultima consulta."));
        JComboBox<Opcion> mascota = new JComboBox<>();
        p.add(new JLabel("Mascota"));
        p.add(mascota);
        tarea(() -> servicio.listar("Mascotas"), filas -> {
            for (var f : filas) {
                mascota.addItem(new Opcion(((Number) f.get("id")).longValue(),
                        f.get("nombre") + " - " + f.get("propietario")));
            }
        });
        JComboBox<String> tipo = new JComboBox<>(new String[] {
                "Ficha del paciente", "Constancia de atencion" });
        JComboBox<String> formato = new JComboBox<>(new String[] {"Texto",
                "HTML" });
        p.add(tipo);
        p.add(formato);
        JButton exportar = boton("Exportar documento");
        JButton vista = new JButton("Vista previa");
        JButton imprimir = new JButton("Imprimir");
        p.add(vista);
        p.add(exportar);
        p.add(imprimir);
        vista.addActionListener(e -> {
            try {
                long id = elegido(mascota);
                boolean constancia = tipo.getSelectedIndex() == 1;
                tarea(() -> documentosService.generar(id, constancia, false),
                        texto -> mostrarTexto("Vista previa", texto));
            } catch (Exception ex) {
                error(ex);
            }
        });
        exportar.addActionListener(e -> {
            try {
                long id = elegido(mascota);
                boolean constancia = tipo.getSelectedIndex() == 1;
                boolean html = formato.getSelectedIndex() == 1;
                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File("VetCuida-" + id + (html ? ".html"
                        : ".txt")));
                if (fc.showSaveDialog(ventana) != JFileChooser.APPROVE_OPTION) {
                    return;
                }
                Path destino = fc.getSelectedFile().toPath();
                if (Files.exists(destino) && JOptionPane
                        .showConfirmDialog(ventana, "Reemplazar el archivo?",
                        "Exportar", JOptionPane.YES_NO_OPTION) != JOptionPane
                        .YES_OPTION) {
                    return;
                }
                tarea(() -> {
                    Files.writeString(destino, documentosService.generar(id,
                            constancia, html), StandardCharsets.UTF_8);
                    return true;
                }, ok -> mensaje("Documento exportado."));
            } catch (Exception ex) {
                error(ex);
            }
        });
        imprimir.addActionListener(e -> {
            try {
                long id = elegido(mascota);
                boolean constancia = tipo.getSelectedIndex() == 1;
                tarea(() -> documentosService.generar(id, constancia, false),
                        texto -> {
                    JTextArea area = new JTextArea(texto);
                    area.setLineWrap(true);
                    area.setWrapStyleWord(true);
                    area.setFont(new Font("Monospaced", Font.PLAIN,
                            TAMANO_FUENTE_10));
                    tarea(() -> area.print(), ok -> {
                        if (ok) {
                            mensaje("Documento enviado a impresion.");
                        }
                    });
                });
            } catch (Exception ex) {
                error(ex);
            }
        });
        p.add(new JLabel("Para PDF, puede elegir la " + "impresora PDF "
                + "del sistema si esta disponible."));
        contenido.add(VistasAdaptables.desplazar(p), BorderLayout.CENTER);
    }

    /**
     * Datos inmutables de opcion.
     * @param id Identificador persistente del registro
     * @param nombre Nombre utilizado para identificar el registro
     */
    private record Opcion(long id, String nombre) {

        /**
         *  Ejecuta la operacion de to string.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public String toString() {
            return nombre;
        }
    }

    /**
     * Ejecuta la operacion de elegido.
     * @param combo Combo
     * @return resultado de la operacion
     */
    private long elegido(final JComboBox<Opcion> combo) {
        if (combo.getSelectedItem() == null) {
            throw new ReglaNegocioException("Primero registre los datos "
                    + "requeridos.");
        }
        return ((Opcion) combo.getSelectedItem()).id();
    }

    /**
     * Ejecuta la operacion de mostrar texto.
     * @param titulo Titulo
     * @param texto Texto
     */
    private void mostrarTexto(final String titulo, final String texto) {
        JTextArea t = new JTextArea(texto, DIMENSION_TEXTO_20,
                DIMENSION_TEXTO_60);
        t.setEditable(false);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(ventana, new JScrollPane(t), titulo,
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Ejecuta la operacion de boton.
     * @param texto Texto
     * @return resultado de la operacion
     */
    private JButton boton(final String texto) {
        JButton b = new JButton(texto);
        b.setBackground(verde);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        return b;
    }

    /**
     * Ejecuta la operacion de mensaje.
     * @param m M
     */
    private void mensaje(final String m) {
        JOptionPane.showMessageDialog(ventana, m, "VetCuida", JOptionPane
                .INFORMATION_MESSAGE);
    }

    /**
     * Ejecuta la operacion de error.
     * @param e E
     */
    private void error(final Throwable e) {
        Formulario.error(ventana, e);
    }

    /**
     * Ejecuta la operacion de tarea.
     * @param <T> tipo de resultado de la operacion
     * @param trabajo Trabajo
     * @param resultado Resultado
     */
    private <T> void tarea(final Callable<T> trabajo, final Consumer<T>
            resultado) {
        tareas.ejecutar(trabajo, resultado, () -> {
        });
    }

    /**
     * Ejecuta la operacion de tarea.
     * @param <T> tipo de resultado de la operacion
     * @param trabajo Trabajo
     * @param resultado Resultado
     * @param fallo Fallo
     */
    private <T> void tarea(final Callable<T> trabajo, final Consumer<T>
            resultado, final Runnable fallo) {
        tareas.ejecutar(trabajo, resultado, fallo);
    }
}

