package com.vetcuida.ui.component;

import java.util.concurrent.ExecutionException;

import com.vetcuida.exception.ReglaNegocioException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Construccion uniforme de formularios modales con persistencia en segundo
 * plano.
 */
public final class Formulario {

    /**
     * Valor de limite max 340.
     */
    private static final int LIMITE_MAX_340 = 340;

    /**
     * Valor de limite min 760.
     */
    private static final int LIMITE_MIN_760 = 760;

    /**
     * Valor de dimension ventana 760.
     */
    private static final int DIMENSION_VENTANA_760 = 760;

    /**
     * Valor de dimension texto 30.
     */
    private static final int DIMENSION_TEXTO_30 = 30;

    /**
     * Valor de dimension texto 4.
     */
    private static final int DIMENSION_TEXTO_4 = 4;

    /**
     * Valor de columnas campo 30.
     */
    private static final int COLUMNAS_CAMPO_30 = 30;

    /**
     * Valor de espacio layout 10.
     */
    private static final int ESPACIO_LAYOUT_10 = 10;

    /**
     * Valor de espacio layout 6.
     */
    private static final int ESPACIO_LAYOUT_6 = 6;

    /**
     * Valor de margen 18.
     */
    private static final int MARGEN_18 = 18;

    /**
     * Campos.
     */
    private final JPanel campos = new JPanel(new GridBagLayout());

    /**
     * Fila.
     */
    private int fila;

    /**
     * Inicializa las dependencias y el estado del componente.
     */
    public Formulario() {
        campos.setBorder(BorderFactory.createEmptyBorder(MARGEN_18, MARGEN_18,
                MARGEN_18, MARGEN_18));
    }

    /**
     *  Ejecuta la operacion de agregar.
     *  @param etiqueta Etiqueta
     *  @param campo Campo
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void agregar(final String etiqueta, final JComponent campo) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = fila++;
        g.gridx = 0;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(ESPACIO_LAYOUT_6, ESPACIO_LAYOUT_6,
                ESPACIO_LAYOUT_6, ESPACIO_LAYOUT_10);
        campos.add(new JLabel(etiqueta), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        campos.add(campo, g);
    }

    /**
     *  Ejecuta la operacion de texto.
     *  @param etiqueta Etiqueta
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public JTextField texto(final String etiqueta) {
        var c = new JTextField(COLUMNAS_CAMPO_30);
        agregar(etiqueta, c);
        return c;
    }

    /**
     *  Ejecuta la operacion de largo.
     *  @param etiqueta Etiqueta
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public JTextArea largo(final String etiqueta) {
        var c = new JTextArea(DIMENSION_TEXTO_4, DIMENSION_TEXTO_30);
        c.setLineWrap(true);
        c.setWrapStyleWord(true);
        agregar(etiqueta, new JScrollPane(c));
        return c;
    }

    /**
     *  Ejecuta la operacion de fecha.
     *  @param etiqueta Etiqueta
     *  @param inicial Inicial
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public CampoFecha fecha(final String etiqueta, final LocalDate inicial) {
        var c = new CampoFecha(inicial == null ? "" : inicial.toString(),
                false);
        agregar(etiqueta, c);
        return c;
    }

    /**
     * Datos inmutables de opcion.
     * @param id Identificador persistente del registro
     * @param texto Texto
     */
    public record Opcion(long id, String texto) {

        /**
         *  Ejecuta la operacion de to string.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public String toString() {
            return texto;
        }
    }

    /**
     *  Ejecuta la operacion de elegir.
     *  @param etiqueta Etiqueta
     *  @param filas Filas
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public JComboBox<Opcion> elegir(final String etiqueta, final
            List<Map<String, Object>> filas) {
        JComboBox<Opcion> c = new JComboBox<>();
        for (var f : filas) {
            Object titulo = f.getOrDefault("nombre", f.getOrDefault("mascota",
                    f.getOrDefault("nombres", f.getOrDefault("descripcion",
                    "Registro"))));
            c.addItem(new Opcion(((Number) f.get("id")).longValue(), "#" + f
                    .get("id") + " - " + titulo));
        }
        agregar(etiqueta, c);
        return c;
    }

    /**
     * Ejecuta la operacion de id.
     * @param c C
     * @return resultado de la operacion
     */
    public static long id(final JComboBox<Opcion> c) {
        if (c.getSelectedItem() == null) {
            throw new ReglaNegocioException("Faltan registros del catalogo "
                    + "seleccionado.");
        }
        return ((Opcion) c.getSelectedItem()).id();
    }

    /**
     * Ejecuta la operacion de decimal.
     * @param c C
     * @return resultado de la operacion
     */
    public static BigDecimal decimal(final JTextField c) {
        return c.getText().isBlank() ? null : new BigDecimal(c.getText()
                .strip().replace(',', '.'));
    }

    /**
     *  Ejecuta la operacion de mostrar.
     *  @param padre Padre
     *  @param titulo Titulo
     *  @param capturar Capturar
     *  @param guardado Guardado
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void mostrar(final Component padre, final String titulo, final
            Supplier<Callable<?>> capturar, final Runnable guardado) {
        JDialog d = new JDialog(SwingUtilities.getWindowAncestor(padre),
                titulo, Dialog.ModalityType.APPLICATION_MODAL);
        d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JButton guardar = new JButton("Guardar");
        JButton cancelar = new JButton("Cancelar");
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.add(cancelar);
        acciones.add(guardar);
        cancelar.addActionListener(e -> d.dispose());
        guardar.addActionListener(e -> {
            try {
                Callable<?> trabajo = capturar.get();
                guardar.setEnabled(false);
                cancelar.setEnabled(false);
                d.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
                new SwingWorker<Object, Void>() {

                    /**
                     *  Ejecuta la operacion de do in background.
                     *  @return resultado de la operacion
                     *  @throws Exception si no puede completarse la operacion
                     * @implSpec Las subclases conservan
                     * el contrato del caso de uso.
                     */
                    protected Object doInBackground() throws Exception {
                        return trabajo.call();
                    }

                    /**
                     *  Ejecuta la operacion de done.
                     * @implSpec Las subclases conservan
                     * el contrato del caso de uso.
                     */
                    protected void done() {
                        try {
                            get();
                            d.dispose();
                            guardado.run();
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                            guardar.setEnabled(true);
                            cancelar.setEnabled(true);
                            d.setDefaultCloseOperation(JDialog
                                    .DISPOSE_ON_CLOSE);
                        } catch (ExecutionException | RuntimeException ex) {
                            guardar.setEnabled(true);
                            cancelar.setEnabled(true);
                            d.setDefaultCloseOperation(JDialog
                                    .DISPOSE_ON_CLOSE);
                            error(d, ex);
                        }
                    }
                }.execute();
            } catch (Exception ex) {
                error(d, ex);
            }
        });
        d.add(new JScrollPane(campos));
        d.add(acciones, BorderLayout.SOUTH);
        d.pack();
        Ventanas.ajustar(d, DIMENSION_VENTANA_760, Math.min(LIMITE_MIN_760,
                Math.max(LIMITE_MAX_340, d.getHeight())));
        d.setLocationRelativeTo(padre);
        d.setVisible(true);
    }

    /**
     * Ejecuta la operacion de error.
     * @param padre Padre
     * @param e E
     */
    public static void error(final Component padre, final Throwable e) {
        JOptionPane.showMessageDialog(padre, ErroresPresentacion.mensaje(e),
                "Revise los datos", JOptionPane.WARNING_MESSAGE);
    }
}

