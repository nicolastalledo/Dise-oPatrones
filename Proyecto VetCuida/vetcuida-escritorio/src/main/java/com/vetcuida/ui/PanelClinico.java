package com.vetcuida.ui;

import java.util.concurrent.ExecutionException;

import com.vetcuida.dto.LineaReceta;
import com.vetcuida.service.ConsultaDatos;
import com.vetcuida.service.DesparasitacionService;
import com.vetcuida.service.IdentificacionService;
import com.vetcuida.service.NotasClinicasService;
import com.vetcuida.service.RecetasService;
import com.vetcuida.service.SignosService;
import com.vetcuida.ui.component.Formulario;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Componente de panel clinico.
 */
public final class PanelClinico extends JPanel {

    /**
     * Valor de dimension panel 100.
     */
    private static final int DIMENSION_PANEL_100 = 100;

    /**
     * Valor de dimension panel 450.
     */
    private static final int DIMENSION_PANEL_450 = 450;

    /**
     * Valor de altura fila 26.
     */
    private static final int ALTURA_FILA_26 = 26;

    /**
     * Valor de dimension texto 60.
     */
    private static final int DIMENSION_TEXTO_60 = 60;

    /**
     * Valor de dimension texto 18.
     */
    private static final int DIMENSION_TEXTO_18 = 18;

    /**
     * Valor de limite set preferred width 190.
     */
    private static final int LIMITE_SET_PREFERRED_WIDTH_190 = 190;

    /**
     * Valor de limite set preferred width 65.
     */
    private static final int LIMITE_SET_PREFERRED_WIDTH_65 = 65;

    /**
     * Valor de altura fila 32.
     */
    private static final int ALTURA_FILA_32 = 32;

    /**
     * Valor de espacio layout 10.
     */
    private static final int ESPACIO_LAYOUT_10 = 10;

    /**
     * Recetas.
     */
    private final RecetasService recetas;

    /**
     * Signos.
     */
    private final SignosService signos;

    /**
     * Desparasitacion.
     */
    private final DesparasitacionService desparasitacion;

    /**
     * Notas.
     */
    private final NotasClinicasService notas;

    /**
     * Identificacion.
     */
    private final IdentificacionService identificacion;

    /**
     * Clinica.
     */
    private final ConsultaDatos clinica;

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
    };

    /**
     * Tabla.
     */
    private final JTable tabla = new JTable(modelo);

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorRecetas Valor recetas
     * @param valorSignos Valor signos
     * @param valorDesparasitacion Valor desparasitacion
     * @param valorNotas Valor notas
     * @param valorIdentificacion Valor identificacion
     * @param valorClinica Valor clinica
     * @param valorModulo Valor modulo
     */
    public PanelClinico(final RecetasService valorRecetas, final SignosService
            valorSignos, final DesparasitacionService valorDesparasitacion,
            final NotasClinicasService valorNotas, final IdentificacionService
            valorIdentificacion, final ConsultaDatos valorClinica, final
            String valorModulo) {
        super(new BorderLayout(ESPACIO_LAYOUT_10, ESPACIO_LAYOUT_10));
        this.recetas = valorRecetas;
        this.signos = valorSignos;
        this.desparasitacion = valorDesparasitacion;
        this.notas = valorNotas;
        this.identificacion = valorIdentificacion;
        this.clinica = valorClinica;
        this.modulo = valorModulo;
        setOpaque(false);
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.setOpaque(false);
        JButton actualizar = new JButton("Actualizar");
        barra.add(actualizar);
        actualizar.addActionListener(e -> cargar());
        if (!valorModulo.equals("Historial membresias")) {
            JButton registrar = new JButton(valorModulo.equals("Chips")
                    ? "Registrar / actualizar chip" : "Registrar");
            barra.add(registrar);
            registrar.addActionListener(e -> formulario());
        }
        JButton detalle = new JButton("Ver detalle");
        barra.add(detalle);
        detalle.addActionListener(e -> detalle());
        add(barra, BorderLayout.NORTH);
        tabla.setRowHeight(ALTURA_FILA_32);
        tabla.setAutoCreateRowSorter(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        add(new JScrollPane(tabla));
        add(new JLabel(valorModulo.equals("Correcciones")
                ? "Las notas se anexan con autor " + "y fecha. "
                + "El texto original se conserva."
                : "Seleccione una fila para ver " + "todos sus " + "campos."),
                BorderLayout.SOUTH);
        cargar();
    }

    /**
     * Filas.
     */
    private List<Map<String, Object>> filas = List.of();

    /**
     * Ejecuta la operacion de cargar.
     */
    private void cargar() {
        async(() -> clinica.listar(modulo), datos -> {
            filas = datos;
            String[] columnas = datos.isEmpty() ? new String[] {"id" }
                    : datos.get(0).keySet().toArray(String[]::new);
            modelo.setColumnIdentifiers(columnas);
            modelo.setRowCount(0);
            for (var f : datos) {
                modelo.addRow(Arrays.stream(columnas).map(f::get).toArray());
            }
            for (int i = 0; i < tabla.getColumnCount(); i++) {
                tabla.getColumnModel().getColumn(i).setPreferredWidth(i == 0
                        ? LIMITE_SET_PREFERRED_WIDTH_65
                        : LIMITE_SET_PREFERRED_WIDTH_190);
            }
        });
    }

    /**
     * Ejecuta la operacion de detalle.
     */
    private void detalle() {
        int seleccion = tabla.getSelectedRow();
        if (seleccion < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una fila.");
            return;
        }
        var f = filas.get(tabla.convertRowIndexToModel(seleccion));
        long id = ((Number) f.get("id")).longValue();
        async(() -> {
            StringBuilder s = new StringBuilder();
            f.forEach((k, v) -> s.append(k).append(": ").append(v)
                    .append('\n'));
            if (modulo.equals("Recetas")) {
                for (var linea : clinica.listar("Detalle recetas")) {
                    if (((Number) linea.get("receta_id")).longValue() == id) {
                        s.append("\n").append(linea);
                    }
                }
            }
            return s.toString();
        }, texto -> {
            JTextArea t = new JTextArea(texto, DIMENSION_TEXTO_18,
                    DIMENSION_TEXTO_60);
            t.setEditable(false);
            t.setLineWrap(true);
            t.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(this, new JScrollPane(t), "Detalle",
                    JOptionPane.INFORMATION_MESSAGE);
        });
    }

    /**
     * Ejecuta la operacion de formulario.
     */
    private void formulario() {
        async(() -> {
            Map<String, List<Map<String, Object>>> c = new HashMap<>();
            switch (modulo) {
                case "Recetas" -> {
                        c.put("Consultas", clinica.listar("Consultas"));
                        c.put("Medicamentos", clinica.listar("Medicamentos"));
                    }
                case "Signos vitales", "Correcciones" ->
                    c.put("Consultas", clinica.listar("Consultas"));
                case "Desparasitaciones" -> {
                        c.put("Mascotas", clinica.listar("Mascotas"));
                        c.put("Veterinarios", clinica.listar("Veterinarios"));
                    }
                case "Chips" ->
                    c.put("Mascotas", clinica.listar("Mascotas"));
                default -> {
                    }
            }
            return c;
        }, this::formularioCargado);
    }

    /**
     * Ejecuta la operacion de formulario cargado.
     * @param catalogos Catalogos
     */
    private void formularioCargado(final Map<String, List<Map<String,
            Object>>> catalogos) {
        Formulario f = new Formulario();
        Supplier<Callable<?>> guardar;
        switch (modulo) {
            case "Medicamentos" -> {
                    var nombre = f.texto("Nombre");
                    var presentacion = f.texto("Presentacion");
                    var concentracion = f.texto("Concentracion");
                    guardar = () -> {
                        String n = nombre.getText();
                        String p = presentacion.getText();
                        String c = concentracion.getText();
                        return () -> recetas.medicamento(n, p, c);
                    };
                }
            case "Chips" -> {
                    var mascota = f.elegir("Mascota", catalogos
                            .get("Mascotas"));
                    var numero = f.texto("Numero de chip (15 digitos)");
                    var fecha = f.fecha("Implantacion", LocalDate.now());
                    guardar = () -> {
                        long id = Formulario.id(mascota);
                        String n = numero.getText().strip();
                        LocalDate d = fecha.fecha();
                        return () -> {
                            identificacion.guardar(id, n, d);
                            return true;
                        };
                    };
                }
            case "Desparasitaciones" -> {
                    var mascota = f.elegir("Mascota", catalogos
                            .get("Mascotas"));
                    var vet = f.elegir("Veterinario", catalogos
                            .get("Veterinarios"));
                    var producto = f.texto("Producto aplicado");
                    var aplicacion = f.fecha("Aplicacion", LocalDate.now());
                    var proxima = f.fecha("Proxima dosis (opcional)", null);
                    guardar = () -> {
                        long m = Formulario.id(mascota);
                        long v = Formulario.id(vet);
                        String p = producto.getText();
                        LocalDate a = aplicacion.fecha();
                        LocalDate z = proxima.fecha();
                        return () -> desparasitacion.desparasitar(m, v, p, a,
                                z);
                    };
                }
            case "Signos vitales" -> {
                    var consulta = f.elegir("Consulta", catalogos
                            .get("Consultas"));
                    var peso = f.texto("Peso kg (opcional)");
                    var temperatura = f.texto("Temperatura C (opcional)");
                    var pulso = f.texto("Frecuencia cardiaca por minuto "
                            + "(opcional)");
                    guardar = () -> {
                        long c = Formulario.id(consulta);
                        BigDecimal p = Formulario.decimal(peso);
                        BigDecimal t = Formulario.decimal(temperatura);
                        Integer fc = pulso.getText().isBlank() ? null
                                : Integer.valueOf(pulso.getText().strip());
                        return () -> signos.signos(c, p, t, fc);
                    };
                }
            case "Correcciones" -> {
                    var consulta = f.elegir("Consulta original", catalogos
                            .get("Consultas"));
                    var motivo = f.texto("Motivo de la nota");
                    var nota = f.largo("Correccion / aclaracion");
                    guardar = () -> {
                        long c = Formulario.id(consulta);
                        String m = motivo.getText();
                        String n = nota.getText();
                        return () -> notas.corregir(c, m, n);
                    };
                }
            case "Recetas" -> {
                    guardar = prepararReceta(f, catalogos);
                }
            default ->
                throw new IllegalArgumentException(modulo);
        }
        f.mostrar(this, "Registrar - " + modulo, guardar, this::cargar);
    }

    /**
     * Ejecuta la operacion de async.
     * @param <T> tipo de resultado de la operacion
     * @param trabajo Trabajo
     * @param resultado Resultado
     */
    private <T> void async(final Callable<T> trabajo, final Consumer<T>
            resultado) {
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
                    resultado.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException | RuntimeException e) {
                    Formulario.error(PanelClinico.this, e);
                }
            }
        }.execute();
    }

    /**
     * Ejecuta la operacion de preparar receta.
     * @param f F
     * @param catalogos Catalogos
     * @return resultado de la operacion
     */
    private Supplier<Callable<?>> prepararReceta(final Formulario f, final
            Map<String, List<Map<String, Object>>> catalogos) {
        var consulta = f.elegir("Consulta", catalogos.get("Consultas"));
        var medicamento = f.elegir("Medicamento", catalogos
                .get("Medicamentos"));
        var dosis = f.texto("Dosis indicada por veterinario");
        var frecuencia = f.texto("Frecuencia");
        var duracion = f.texto("Duracion");
        var observaciones = f.largo("Observaciones");
        DefaultTableModel lineas = new DefaultTableModel(new String[] {
                "Medicamento", "Dosis", "Frecuencia", "Duracion" }, 0) {

            /**
             *  Ejecuta la operacion de is cell editable.
             *  @param r R
             *  @param c C
             *  @return resultado de la operacion
             * @implSpec Las subclases
             * conservan el contrato del
             * caso de uso.
             */
            public boolean isCellEditable(final int r, final int c) {
                return false;
            }
        };
        JTable tablaLineas = new JTable(lineas);
        tablaLineas.setRowHeight(ALTURA_FILA_26);
        JScrollPane scroll = new JScrollPane(tablaLineas);
        scroll.setPreferredSize(new Dimension(DIMENSION_PANEL_450,
                DIMENSION_PANEL_100));
        f.agregar("Medicamentos de la receta", scroll);
        List<LineaReceta> items = new ArrayList<>();
        JPanel botones = new JPanel(new FlowLayout());
        JButton agregar = new JButton("Agregar medicamento");
        JButton quitar = new JButton("Quitar seleccionado");
        botones.add(agregar);
        botones.add(quitar);
        f.agregar("Detalle", botones);
        agregar.addActionListener(e -> {
            try {
                if (dosis.getText().isBlank() || frecuencia.getText()
                        .isBlank() || duracion.getText().isBlank()) {
                    throw new
                            IllegalArgumentException(
                                    "Complete dosis, frecuencia y "
                                    + "duracion.");
                }
                long id = Formulario.id(medicamento);
                items.add(new LineaReceta(id, dosis.getText(), frecuencia
                        .getText(), duracion.getText()));
                lineas.addRow(new Object[] {medicamento.getSelectedItem(),
                        dosis.getText(), frecuencia.getText(), duracion
                        .getText() });
                dosis.setText("");
                frecuencia.setText("");
                duracion.setText("");
            } catch (Exception ex) {
                Formulario.error(this, ex);
            }
        });
        quitar.addActionListener(e -> {
            int i = tablaLineas.getSelectedRow();
            if (i >= 0) {
                items.remove(i);
                lineas.removeRow(i);
            }
        });
        return () -> {
            long c = Formulario.id(consulta);
            String obs = observaciones.getText();
            List<LineaReceta> copia = List.copyOf(items);
            return () -> recetas.receta(c, obs, copia);
        };
    }
}

