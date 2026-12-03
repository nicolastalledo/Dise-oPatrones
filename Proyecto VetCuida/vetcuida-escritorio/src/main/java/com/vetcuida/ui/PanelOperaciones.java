package com.vetcuida.ui;

import java.util.concurrent.ExecutionException;

import com.vetcuida.service.ConsultaDatos;
import com.vetcuida.service.EsperaService;
import com.vetcuida.service.PresupuestosService;
import com.vetcuida.service.TratamientosService;
import com.vetcuida.ui.component.CampoFecha;
import com.vetcuida.ui.component.Formulario;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Operaciones complementarias. Los permisos y transacciones se resuelven en
 * servicios.
 */
public final class PanelOperaciones extends JPanel {

    /**
     * Valor de dias 7.
     */
    private static final int DIAS_7 = 7;

    /**
     * Valor de margen 20.
     */
    private static final int MARGEN_20 = 20;

    /**
     * Valor de columnas campo 30.
     */
    private static final int COLUMNAS_CAMPO_30 = 30;

    /**
     * Valor de limite set preferred width 180.
     */
    private static final int LIMITE_SET_PREFERRED_WIDTH_180 = 180;

    /**
     * Valor de limite set preferred width 55.
     */
    private static final int LIMITE_SET_PREFERRED_WIDTH_55 = 55;

    /**
     * Valor de altura fila 32.
     */
    private static final int ALTURA_FILA_32 = 32;

    /**
     * Valor de dimension texto 60.
     */
    private static final int DIMENSION_TEXTO_60 = 60;

    /**
     * Valor de dimension texto 12.
     */
    private static final int DIMENSION_TEXTO_12 = 12;

    /**
     * Valor de espacio layout 12.
     */
    private static final int ESPACIO_LAYOUT_12 = 12;

    /**
     * Valor de espacio layout 10.
     */
    private static final int ESPACIO_LAYOUT_10 = 10;

    /**
     * Tratamientos.
     */
    private final TratamientosService tratamientos;

    /**
     * Espera.
     */
    private final EsperaService espera;

    /**
     * Clinica.
     */
    private final ConsultaDatos clinica;

    /**
     * Presupuestos.
     */
    private final PresupuestosService presupuestos;

    /**
     * Modulo.
     */
    private final String modulo;

    /**
     * Modelo.
     */
    private final DefaultTableModel modelo = new DefaultTableModel() {

        /**
         *  Ejecuta la operacion de is cell editable.
         *  @param r R
         *  @param c C
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public boolean isCellEditable(final int r, final int c) {
            return false;
        }

        /**
         *  Obtiene column class.
         *  @param c C
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public Class<?> getColumnClass(final int c) {
            return c == 0 ? Long.class : Object.class;
        }
    };

    /**
     * Tabla.
     */
    private final JTable tabla = new JTable(modelo);

    /**
     * Datos inmutables de opcion.
     * @param id Identificador persistente del registro
     * @param texto Texto
     */
    private record Opcion(long id, String texto) {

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
     * Inicializa las dependencias y el estado del componente.
     * @param valorTratamientos Valor tratamientos
     * @param valorEspera Valor espera
     * @param valorClinica Valor clinica
     * @param valorPresupuestos Valor presupuestos
     * @param valorModulo Valor modulo
     */
    public PanelOperaciones(final TratamientosService valorTratamientos, final
            EsperaService valorEspera, final ConsultaDatos valorClinica, final
            PresupuestosService valorPresupuestos, final String valorModulo) {
        super(new BorderLayout(ESPACIO_LAYOUT_10, ESPACIO_LAYOUT_12));
        this.tratamientos = valorTratamientos;
        this.espera = valorEspera;
        this.clinica = valorClinica;
        this.presupuestos = valorPresupuestos;
        this.modulo = valorModulo;
        setOpaque(false);
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.setOpaque(false);
        JButton actualizar = new JButton("Actualizar");
        barra.add(actualizar);
        actualizar.addActionListener(e -> cargar());
        if (valorModulo.equals("Espera") || valorModulo
                .equals("Tratamientos")) {
            JButton registrar = new JButton("Registrar");
            barra.add(registrar);
            registrar.addActionListener(e -> formulario());
        }
        if (valorModulo.equals("Espera")) {
            JButton cerrar = new JButton("Retirar de espera");
            barra.add(cerrar);
            cerrar.addActionListener(e -> {
                long id = seleccion();
                if (id > 0 && JOptionPane.showConfirmDialog(this,
                        "Retirar la solicitud seleccionada?", "Confirmar",
                        JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    async(() -> {
                        espera.cerrarEspera(id);
                        return true;
                    }, ok -> cargar());
                }
            });
        }
        if (valorModulo.equals("Presupuestos guardados")) {
            JButton detalle = new JButton("Ver detalle");
            JButton anular = new JButton("Anular");
            barra.add(detalle);
            barra.add(anular);
            detalle.addActionListener(e -> {
                long id = seleccion();
                if (id > 0) {
                    async(() -> presupuestos.detallePresupuesto(id), filas -> {
                        JTextArea t = new JTextArea(filas.toString(),
                                DIMENSION_TEXTO_12, DIMENSION_TEXTO_60);
                        t.setLineWrap(true);
                        t.setWrapStyleWord(true);
                        t.setEditable(false);
                        JOptionPane.showMessageDialog(this, new
                                JScrollPane(t), "Detalle del presupuesto",
                                JOptionPane.INFORMATION_MESSAGE);
                    });
                }
            });
            anular.addActionListener(e -> {
                long id = seleccion();
                if (id < 0) {
                    return;
                }
                String motivo = JOptionPane.showInputDialog(this,
                        "Motivo de anulacion:");
                if (motivo != null) {
                    async(() -> {
                        presupuestos.anularPresupuesto(id, motivo);
                        return true;
                    }, ok -> cargar());
                }
            });
        }
        add(barra, BorderLayout.NORTH);
        tabla.setAutoCreateRowSorter(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(ALTURA_FILA_32);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        add(new JScrollPane(tabla));
        add(new JLabel(valorModulo.equals("Espera")
                ? "Orden inicial: urgencia > " + "membresia "
                + "vigente > llegada. Ordenar " + "cabeceras "
                + "solo cambia la vista." : valorModulo.equals("Proximas dosis")
                ? "Dosis vencidas o previstas en los "
                + "proximos 30 dias. No envia correos " + "automaticamente."
                : "Los registros se conservan en H2."), BorderLayout.SOUTH);
        cargar();
    }

    /**
     * Ejecuta la operacion de seleccion.
     * @return resultado de la operacion
     */
    private long seleccion() {
        if (tabla.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una fila.");
            return -1;
        }
        return ((Number) modelo.getValueAt(tabla.convertRowIndexToModel(tabla
                .getSelectedRow()), 0)).longValue();
    }

    /**
     * Ejecuta la operacion de cargar.
     */
    private void cargar() {
        async(() -> clinica.listar(modulo), filas -> {
            String[] cols = switch (modulo) {
                case "Espera" ->
                    new String[] {"id", "mascota", "urgente", "prioridad",
                            "ingreso", "motivo" };
                case "Tratamientos" ->
                    new String[] {"id", "mascota", "consulta", "descripcion",
                            "inicio", "fin" };
                case "Proximas dosis" ->
                    new String[] {"id", "mascota", "propietario", "telefono",
                            "correo", "tipo", "producto", "proxima_dosis",
                            "estado" };
                default ->
                    new String[] {"id", "fecha", "mascota", "propietario",
                            "descripcion", "subtotal", "descuento", "total",
                            "estado", "motivo_anulacion" };
            };
            modelo.setColumnIdentifiers(cols);
            modelo.setRowCount(0);
            for (var f : filas) {
                modelo.addRow(Arrays.stream(cols).map(f::get).toArray());
            }
            for (int i = 0; i < tabla.getColumnCount(); i++) {
                tabla.getColumnModel().getColumn(i).setPreferredWidth(i == 0
                        ? LIMITE_SET_PREFERRED_WIDTH_55
                        : LIMITE_SET_PREFERRED_WIDTH_180);
            }
        });
    }

    /**
     * Ejecuta la operacion de campo.
     * @param panel Panel
     * @param etiqueta Etiqueta
     * @param inicial Inicial
     * @return resultado de la operacion
     */
    private JTextField campo(final JPanel panel, final String etiqueta, final
            String inicial) {
        var t = new JTextField(inicial, COLUMNAS_CAMPO_30);
        panel.add(new JLabel(etiqueta));
        panel.add(t);
        return t;
    }

    /**
     * Ejecuta la operacion de formulario.
     */
    private void formulario() {
        async(() -> clinica.listar(modulo.equals("Espera") ? "Mascotas"
                : "Consultas"), filas -> {
            if (filas.isEmpty()) {
                JOptionPane.showMessageDialog(this, modulo.equals("Espera")
                        ? "Registre primero una mascota."
                        : "Registre primero una consulta.");
                return;
            }
            JDialog d = new JDialog(SwingUtilities.getWindowAncestor(this),
                    "Registrar " + modulo, Dialog.ModalityType
                    .APPLICATION_MODAL);
            JPanel p = new JPanel(new GridLayout(0, 2, ESPACIO_LAYOUT_12,
                    ESPACIO_LAYOUT_12));
            p.setBorder(BorderFactory.createEmptyBorder(MARGEN_20, MARGEN_20,
                    MARGEN_20, MARGEN_20));
            JComboBox<Opcion> opciones = new JComboBox<>();
            for (var f : filas) {
                opciones.addItem(new Opcion(((Number) f.get("id"))
                        .longValue(), "#" + f.get("id") + " - " + f.get(modulo
                        .equals("Espera") ? "nombre" : "mascota")));
            }
            p.add(new JLabel(modulo.equals("Espera") ? "Mascota" : "Consulta"));
            p.add(opciones);
            var descripcion = campo(p, modulo.equals("Espera") ? "Motivo"
                    : "Tratamiento / indicaciones", "");
            JCheckBox urgente = new JCheckBox("Urgencia identificada por "
                    + "personal clinico");
            var fechaInicio = new CampoFecha(LocalDate.now().toString(), false);
            var fechaFin = new CampoFecha(LocalDate.now().plusDays(DIAS_7)
                    .toString(), false);
            JTextField inicio = fechaInicio.campo();
            JTextField fin = fechaFin.campo();
            if (modulo.equals("Espera")) {
                p.add(new JLabel("Prioridad clinica"));
                p.add(urgente);
            } else {
                p.add(new JLabel("Inicio (AAAA-MM-DD)"));
                p.add(fechaInicio);
                p.add(new JLabel("Fin (AAAA-MM-DD)"));
                p.add(fechaFin);
            }
            JButton guardar = new JButton("Guardar");
            JButton cancelar = new JButton("Cancelar");
            p.add(cancelar);
            p.add(guardar);
            cancelar.addActionListener(e -> d.dispose());
            guardar.addActionListener(e -> {
                try {
                    long id = ((Opcion) opciones.getSelectedItem()).id();
                    String texto = descripcion.getText();
                    boolean prioridad = urgente.isSelected();
                    LocalDate a = LocalDate.parse(inicio.getText());
                    LocalDate z = LocalDate.parse(fin.getText());
                    guardar.setEnabled(false);
                    new SwingWorker<Long, Void>() {

                        /**
                         *  Ejecuta la operacion de do in background.
                         *  @return resultado de la operacion
                         * @implSpec Las subclases
                         * conservan el contrato del
                         * caso de uso.
                         */
                        protected Long doInBackground() {
                            return modulo.equals("Espera") ? espera
                                    .agregarEspera(id, prioridad, texto)
                                    : tratamientos.tratamiento(id, texto, a, z);
                        }

                        /**
                         *  Ejecuta la operacion de done.
                         * @implSpec Las subclases
                         * conservan el contrato del
                         * caso de uso.
                         */
                        protected void done() {
                            try {
                                get();
                                d.dispose();
                                cargar();
                            } catch (InterruptedException ex) {
                                Thread.currentThread().interrupt();
                                guardar.setEnabled(true);
                            } catch (ExecutionException | RuntimeException ex) {
                                guardar.setEnabled(true);
                                error(ex);
                            }
                        }
                    }.execute();
                } catch (Exception ex) {
                    error(ex);
                }
            });
            d.add(p);
            d.pack();
            d.setLocationRelativeTo(this);
            d.setVisible(true);
        });
    }

    /**
     * Ejecuta la operacion de error.
     * @param e E
     */
    private void error(final Throwable e) {
        Formulario.error(this, e);
    }

    /**
     * Ejecuta la operacion de async.
     * @param <T> tipo de resultado de la operacion
     * @param trabajo Trabajo
     * @param ok Ok
     */
    private <T> void async(final Callable<T> trabajo, final Consumer<T> ok) {
        new SwingWorker<T, Void>() {

            /**
             *  Ejecuta la operacion de do in background.
             *  @return resultado de la operacion
             *  @throws Exception si no puede completarse la operacion
             * @implSpec Las subclases conservan el contrato del caso de uso.
             */
            protected T doInBackground() throws Exception {
                return trabajo.call();
            }

            /**
             *  Ejecuta la operacion de done.
             * @implSpec Las subclases conservan el contrato del caso de uso.
             */
            protected void done() {
                try {
                    ok.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException | RuntimeException ex) {
                    error(ex);
                }
            }
        }.execute();
    }
}

