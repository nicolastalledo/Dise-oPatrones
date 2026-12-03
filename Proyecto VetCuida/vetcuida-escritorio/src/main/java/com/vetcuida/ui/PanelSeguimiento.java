package com.vetcuida.ui;

import java.util.concurrent.ExecutionException;

import com.vetcuida.model.Diagnostico;
import com.vetcuida.model.Recordatorio;
import com.vetcuida.service.ConsultaDatos;
import com.vetcuida.service.SeguimientoPacienteService;
import com.vetcuida.ui.component.Formulario;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Diagnosticos adicionales y seguimientos manuales; las reglas permanecen en
 * servicios.
 */
public final class PanelSeguimiento extends JPanel {

    /**
     * Valor de altura fila 28.
     */
    private static final int ALTURA_FILA_28 = 28;

    /**
     * Valor de espacio layout 8.
     */
    private static final int ESPACIO_LAYOUT_8 = 8;

    /**
     * Servicio.
     */
    private final SeguimientoPacienteService servicio;

    /**
     * Lecturas.
     */
    private final ConsultaDatos lecturas;

    /**
     * Diagnosticos.
     */
    private final boolean diagnosticos;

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
    };

    /**
     * Tabla.
     */
    private final JTable tabla = new JTable(modelo);

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorServicio Valor servicio
     * @param valorLecturas Valor lecturas
     * @param valorDiagnosticos Valor diagnosticos
     */
    public PanelSeguimiento(final SeguimientoPacienteService valorServicio,
            final ConsultaDatos valorLecturas, final boolean
            valorDiagnosticos) {
        super(new BorderLayout(ESPACIO_LAYOUT_8, ESPACIO_LAYOUT_8));
        this.servicio = valorServicio;
        this.lecturas = valorLecturas;
        this.diagnosticos = valorDiagnosticos;
        setOpaque(false);
        JPanel acciones = new JPanel(new GridLayout(1, 0, ESPACIO_LAYOUT_8,
                ESPACIO_LAYOUT_8));
        JButton nuevo = new JButton("Registrar");
        JButton actualizar = new JButton("Actualizar");
        acciones.add(nuevo);
        acciones.add(actualizar);
        nuevo.addActionListener(e -> formulario());
        actualizar.addActionListener(e -> cargar());
        if (!valorDiagnosticos) {
            JButton atender = new JButton("Marcar atendido");
            acciones.add(atender);
            atender.addActionListener(e -> {
                if (tabla.getSelectedRow() < 0) {
                    JOptionPane.showMessageDialog(this, "Seleccione una fila.");
                    return;
                }
                long id = ((Number) modelo.getValueAt(tabla
                        .convertRowIndexToModel(tabla.getSelectedRow()), 0))
                        .longValue();
                async(() -> {
                    valorServicio.atender(id);
                    return true;
                }, ok -> cargar());
            });
        }
        add(acciones, BorderLayout.NORTH);
        tabla.setRowHeight(ALTURA_FILA_28);
        tabla.setAutoCreateRowSorter(true);
        add(new JScrollPane(tabla));
        cargar();
    }

    /**
     * Ejecuta la operacion de cargar.
     */
    private void cargar() {
        async(() -> diagnosticos ? servicio.diagnosticos() : servicio
                .recordatorios(), filas -> {
            modelo.setColumnIdentifiers(diagnosticos ? new String[] {"ID",
                    "Consulta", "Descripcion", "Codigo" } : new String[] {
                    "ID", "Mascota", "Descripcion", "Fecha", "Atendido" });
            modelo.setRowCount(0);
            for (Object fila : filas) {
                if (fila instanceof Diagnostico d) {
                    modelo.addRow(new Object[] {d.getId(), d.getConsultaId(),
                            d.getDescripcion(), d.getCodigo() });
                } else if (fila instanceof Recordatorio r) {
                    modelo.addRow(new Object[] {r.getId(), r.getMascotaId(),
                            r.getDescripcion(), r.getFecha(), r.isAtendido() });
                }
            }
        });
    }

    /**
     * Ejecuta la operacion de formulario.
     */
    private void formulario() {
        async(() -> lecturas.listar(diagnosticos ? "Consultas" : "Mascotas"),
                filas -> {
            if (filas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Registre primero "
                        + (diagnosticos ? "una consulta." : "una mascota."));
                return;
            }
            Formulario f = new Formulario();
            var referencia = f.elegir(diagnosticos ? "Consulta" : "Mascota",
                    filas);
            var descripcion = f.largo("Descripcion");
            if (diagnosticos) {
                var codigo = f.texto("Codigo opcional");
                f.mostrar(this, "Diagnostico adicional", () -> {
                    long id = Formulario.id(referencia);
                    String d = descripcion.getText();
                    String c = codigo.getText();
                    return () -> servicio.diagnostico(id, d, c);
                }, this::cargar);
            } else {
                var fecha = f.fecha("Fecha de seguimiento", LocalDate.now());
                f.mostrar(this, "Seguimiento manual (no envia " + "mensajes)",
                        () -> {
                    long id = Formulario.id(referencia);
                    String d = descripcion.getText();
                    var dia = fecha.fecha();
                    return () -> servicio.recordatorio(id, d, dia);
                }, this::cargar);
            }
        });
    }

    /**
     * Ejecuta la operacion de async.
     * @param <T> tipo de resultado de la operacion
     * @param tarea Tarea
     * @param terminado Terminado
     */
    private <T> void async(final Callable<T> tarea, final Consumer<T>
            terminado) {
        new SwingWorker<T, Void>() {

            /**
             *  Ejecuta la operacion de do in background.
             *  @return resultado de la operacion
             *  @throws Exception si no puede completarse la operacion
             * @implSpec Las subclases conservan el contrato del caso de uso.
             */
            protected T doInBackground() throws Exception {
                return tarea.call();
            }

            /**
             *  Ejecuta la operacion de done.
             * @implSpec Las subclases conservan el contrato del caso de uso.
             */
            protected void done() {
                try {
                    terminado.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException | RuntimeException e) {
                    Formulario.error(PanelSeguimiento.this, e);
                }
            }
        }.execute();
    }
}

