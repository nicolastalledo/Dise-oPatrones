package com.vetcuida.ui;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.AccionCita;
import com.vetcuida.model.Rol;
import com.vetcuida.pattern.command.CambiarCita;
import com.vetcuida.pattern.command.Invocador;
import com.vetcuida.pattern.memento.BorradorConsulta;
import com.vetcuida.pattern.memento.HistorialBorrador;
import com.vetcuida.pattern.proxy.HistorialClinico;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.AgendaService;
import com.vetcuida.service.ConsultaDatos;
import com.vetcuida.service.ConsultaService;
import com.vetcuida.service.MembresiasService;
import com.vetcuida.service.VacunacionService;
import com.vetcuida.ui.component.CampoFecha;
import com.vetcuida.ui.component.Formulario;
import com.vetcuida.ui.component.TareasVista;
import com.vetcuida.ui.component.Ventanas;
import com.vetcuida.ui.component.VistasAdaptables;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import lombok.RequiredArgsConstructor;

/**
 * Tables and forms for clinical care; the main window only coordinates
 * navigation.
 */
@RequiredArgsConstructor
public final class PanelAtencion {

    /**
     * Valor de dimension texto 60.
     */
    private static final int DIMENSION_TEXTO_60 = 60;

    /**
     * Valor de dimension texto 20.
     */
    private static final int DIMENSION_TEXTO_20 = 20;

    /**
     * Valor de dimension texto 40.
     */
    private static final int DIMENSION_TEXTO_40 = 40;

    /**
     * Valor de dimension texto 4.
     */
    private static final int DIMENSION_TEXTO_4 = 4;

    /**
     * Valor de espacio layout 8.
     */
    private static final int ESPACIO_LAYOUT_8 = 8;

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
     * Valor de dimension texto 25.
     */
    private static final int DIMENSION_TEXTO_25 = 25;

    /**
     * Valor de dimension texto 5.
     */
    private static final int DIMENSION_TEXTO_5 = 5;

    /**
     * Valor de margen 24.
     */
    private static final int MARGEN_24 = 24;

    /**
     * Valor de espacio layout 7.
     */
    private static final int ESPACIO_LAYOUT_7 = 7;

    /**
     * Valor de espacio layout 3.
     */
    private static final int ESPACIO_LAYOUT_3 = 3;

    /**
     * Valor de espacio layout 12.
     */
    private static final int ESPACIO_LAYOUT_12 = 12;

    /**
     * Valor de espacio layout 10.
     */
    private static final int ESPACIO_LAYOUT_10 = 10;

    /**
     * Valor de altura fila 32.
     */
    private static final int ALTURA_FILA_32 = 32;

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
     * Agenda.
     */
    private final AgendaService agenda;

    /**
     * Membresias.
     */
    private final MembresiasService membresias;

    /**
     * Consultas.
     */
    private final ConsultaService consultas;

    /**
     * Vacunas.
     */
    private final VacunacionService vacunas;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Historial.
     */
    private final HistorialClinico historial;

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
     * Invocador.
     */
    private final Invocador invocador = new Invocador();

    /**
     * Verde.
     */
    private final Color verde = new Color(COMPONENTE_RGB_24,
            COMPONENTE_RGB_128, COMPONENTE_RGB_112);

    /**
     *  Ejecuta la operacion de listado.
     *  @param nombre Nombre utilizado para identificar el registro
     *  @param superior Superior
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void listado(final String nombre, final JPanel superior) {
        DefaultTableModel modelo = new DefaultTableModel() {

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
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(ALTURA_FILA_32);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        JPanel cuerpo = new JPanel(new BorderLayout(ESPACIO_LAYOUT_10,
                ESPACIO_LAYOUT_12));
        cuerpo.setOpaque(false);
        JTextField buscar = new JTextField();
        buscar.setToolTipText("Buscar texto en cualquier columna");
        JPanel busqueda = new JPanel(new BorderLayout(ESPACIO_LAYOUT_10, 0));
        busqueda.setOpaque(false);
        busqueda.add(new JLabel("Buscar:"), BorderLayout.WEST);
        busqueda.add(buscar);
        cuerpo.add(busqueda, BorderLayout.NORTH);
        cuerpo.add(new JScrollPane(tabla), BorderLayout.CENTER);
        contenido.add(cuerpo);
        buscar.getDocument().addDocumentListener(new DocumentListener() {

            /**
             * Ejecuta la operacion de filtrar.
             */
            private void filtrar() {
                @SuppressWarnings("unchecked")
                TableRowSorter<TableModel> s = (TableRowSorter<TableModel>)
                        tabla.getRowSorter();
                s.setRowFilter(buscar.getText().isBlank() ? null : RowFilter
                        .regexFilter("(?iu)" + Pattern.quote(buscar
                        .getText())));
            }

            /**
             *  Ejecuta la operacion de insert update.
             *  @param e E
             * @implSpec Las subclases conservan el contrato del caso de uso.
             */
            public void insertUpdate(final DocumentEvent e) {
                filtrar();
            }

            /**
             *  Ejecuta la operacion de remove update.
             *  @param e E
             * @implSpec Las subclases conservan el contrato del caso de uso.
             */
            public void removeUpdate(final DocumentEvent e) {
                filtrar();
            }

            /**
             *  Ejecuta la operacion de changed update.
             *  @param e E
             * @implSpec Las subclases conservan el contrato del caso de uso.
             */
            public void changedUpdate(final DocumentEvent e) {
                filtrar();
            }
        });
        JPanel acciones = new JPanel(new GridLayout(0, ESPACIO_LAYOUT_3,
                ESPACIO_LAYOUT_7, ESPACIO_LAYOUT_7));
        acciones.setOpaque(false);
        boolean recepcion = sesion.rol() != Rol.VETERINARIO;
        if ((List.of("Propietarios", "Mascotas", "Agenda", "Membresias")
                .contains(nombre) && recepcion) || List.of("Consultas",
                "Vacunaciones").contains(nombre)) {
            JButton nuevo = boton(nombre.equals("Membresias")
                    ? "Asignar / renovar" : "Registrar");
            nuevo.addActionListener(e -> formulario(nombre));
            acciones.add(nuevo);
        }
        accionesAgenda(nombre, acciones, tabla, recepcion);
        if (nombre.equals("Agenda") && recepcion) {
            JButton reprogramar = new JButton("Reprogramar");
            acciones.add(reprogramar);
            reprogramar.addActionListener(e -> {
                long id = idSeleccionado(tabla);
                if (id < 0) {
                    return;
                }
                var selectorFecha = new CampoFecha(LocalDateTime.now()
                        .plusDays(1).format(CampoFecha.FECHA_HORA), true);
                if (JOptionPane.showConfirmDialog(ventana, selectorFecha,
                        "Nueva fecha y hora", JOptionPane.OK_CANCEL_OPTION)
                        != JOptionPane.OK_OPTION) {
                    return;
                }
                String fecha = selectorFecha.campo().getText();
                try {
                    LocalDateTime nueva = LocalDateTime.parse(fecha.strip(),
                            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                            .withResolverStyle(ResolverStyle.STRICT));
                    tarea(() -> {
                        agenda.reprogramar(id, nueva);
                        return true;
                    }, ok -> mensaje("Cita reprogramada. Debe "
                            + "confirmarse " + "nuevamente."));
                } catch (Exception ex) {
                    error(ex);
                }
            });
        }
        if (nombre.equals("Mascotas") && sesion.rol() != Rol.RECEPCION) {
            JButton h = new JButton("Ver historial");
            acciones.add(h);
            h.addActionListener(e -> {
                long id = idSeleccionado(tabla);
                if (id > 0) {
                    tarea(() -> historial.consultar(id), filas ->
                            mostrarTexto("Historial clinico", texto(filas)));
                }
            });
        }
        superior.add(acciones, BorderLayout.SOUTH);
        cargarFilas(modelo, nombre);
    }

    /**
     * Ejecuta la operacion de id seleccionado.
     * @param tabla Tabla
     * @return resultado de la operacion
     */
    private long idSeleccionado(final JTable tabla) {
        if (tabla.getSelectedRow() < 0) {
            mensaje("Seleccione una fila.");
            return -1;
        }
        return ((Number) tabla.getModel().getValueAt(tabla
                .convertRowIndexToModel(tabla.getSelectedRow()), 0))
                .longValue();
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
     * Ejecuta la operacion de campo.
     * @param p P
     * @param etiqueta Etiqueta
     * @param valor Valor
     * @return resultado de la operacion
     */
    private JTextField campo(final JPanel p, final String etiqueta, final
            String valor) {
        if (etiqueta.startsWith("Fecha") || etiqueta.startsWith("Inicio")
                || etiqueta.startsWith("Vencimiento") || etiqueta
                .startsWith("Aplicacion") || etiqueta.startsWith("Proxima")) {
            return CampoFecha.agregar(p, etiqueta, valor, etiqueta
                    .contains("HH:mm"));
        }
        JTextField c = new JTextField(valor);
        p.add(new JLabel(etiqueta));
        p.add(c);
        return c;
    }

    /**
     * Ejecuta la operacion de selector.
     * @param p P
     * @param etiqueta Etiqueta
     * @param c C
     */
    private void selector(final JPanel p, final String etiqueta, final
            JComponent c) {
        p.add(new JLabel(etiqueta));
        p.add(c);
    }

    /**
     * Ejecuta la operacion de formulario.
     * @param tipo Tipo
     */
    private void formulario(final String tipo) {
        // Carga de selectores JDBC fuera del EDT. Construccion Swing de
        // vuelta en EDT.
        tarea(() -> {
            Map<String, List<Map<String, Object>>> catalogos = new HashMap<>();
            for (String m : List.of("Propietarios", "Mascotas",
                    "Veterinarios", "Planes", "Vacunas")) {
                catalogos.put(m, servicio.listar(m));
            }
            return catalogos;
        }, catalogos -> formularioCargado(tipo, catalogos));
    }

    /**
     * Ejecuta la operacion de combo.
     * @param c C
     * @param modulo Modulo
     * @param campo Campo
     * @return resultado de la operacion
     */
    private JComboBox<Opcion> combo(final Map<String, List<Map<String,
            Object>>> c, final String modulo, final String campo) {
        JComboBox<Opcion> r = new JComboBox<>();
        for (var f : c.get(modulo)) {
            r.addItem(new Opcion(((Number) f.get("id")).longValue(), f
                    .get(campo) + " (#" + f.get("id") + ")"));
        }
        return r;
    }

    /**
     * Ejecuta la operacion de formulario cargado.
     * @param tipo Tipo
     * @param catalogos Catalogos
     */
    private void formularioCargado(final String tipo, final Map<String,
            List<Map<String, Object>>> catalogos) {
        JDialog d = new JDialog(ventana, "Registrar - " + tipo, true);
        JPanel p = new JPanel(new GridLayout(0, 2, ESPACIO_LAYOUT_12,
                ESPACIO_LAYOUT_12));
        p.setBorder(BorderFactory.createEmptyBorder(MARGEN_24, MARGEN_24,
                MARGEN_24, MARGEN_24));
        Supplier<Callable<Boolean>> guardar;
        switch (tipo) {
            case "Agenda" -> {
                    var mascota = combo(catalogos, "Mascotas", "nombre");
                    selector(p, "Mascota", mascota);
                    var v = combo(catalogos, "Veterinarios", "nombres");
                    selector(p, "Veterinario", v);
                    var f = campo(p, "Fecha (AAAA-MM-DD HH:mm)", LocalDateTime
                            .now().plusDays(1).withSecond(0).withNano(0)
                            .format(DateTimeFormatter
                            .ofPattern("yyyy-MM-dd HH:mm")));
                    var motivo = campo(p, "Motivo", "");
                    guardar = () -> {
                        long a = elegido(mascota);
                        long b = elegido(v);
                        LocalDateTime c = LocalDateTime.parse(f.getText(),
                                DateTimeFormatter
                                .ofPattern("uuuu-MM-dd HH:mm")
                                .withResolverStyle(ResolverStyle.STRICT));
                        String d1 = motivo.getText();
                        return () -> {
                            agenda.cita(a, b, c, d1);
                            return true;
                        };
                    };
                }
            case "Membresias" -> {
                    var propietario = combo(catalogos, "Propietarios",
                            "nombres");
                    selector(p, "Propietario", propietario);
                    var plan = combo(catalogos, "Planes", "nombre");
                    selector(p, "Plan", plan);
                    var ini = campo(p, "Inicio (AAAA-MM-DD)", LocalDate.now()
                            .toString());
                    var fin = campo(p, "Vencimiento", LocalDate.now()
                            .plusMonths(1).toString());
                    guardar = () -> {
                        long a = elegido(propietario);
                        long b = elegido(plan);
                        LocalDate c = LocalDate.parse(ini.getText());
                        LocalDate d1 = LocalDate.parse(fin.getText());
                        return () -> {
                            membresias.membresia(a, b, c, d1);
                            return true;
                        };
                    };
                }
            case "Vacunaciones" -> {
                    var m = combo(catalogos, "Mascotas", "nombre");
                    selector(p, "Mascota", m);
                    var v = combo(catalogos, "Vacunas", "nombre");
                    selector(p, "Vacuna", v);
                    var vet = combo(catalogos, "Veterinarios", "nombres");
                    selector(p, "Veterinario", vet);
                    var f = campo(p, "Aplicacion (AAAA-MM-DD)", LocalDate
                            .now().toString());
                    var prox = campo(p, "Proxima dosis", LocalDate.now()
                            .plusYears(1).toString());
                    var lote = campo(p, "Lote", "");
                    guardar = () -> {
                        long a = elegido(m);
                        long b = elegido(v);
                        long c = elegido(vet);
                        LocalDate d1 = LocalDate.parse(f.getText());
                        LocalDate e1 = LocalDate.parse(prox.getText());
                        String f1 = lote.getText();
                        return () -> {
                            vacunas.vacunacion(a, b, c, d1, e1, f1);
                            return true;
                        };
                    };
                }
            case "Consultas" -> {
                    var m = combo(catalogos, "Mascotas", "nombre");
                    selector(p, "Mascota", m);
                    var v = combo(catalogos, "Veterinarios", "nombres");
                    selector(p, "Veterinario", v);
                    var motivo = campo(p, "Motivo", "");
                    JTextArea diagnostico = new JTextArea(DIMENSION_TEXTO_5,
                            DIMENSION_TEXTO_25);
                    diagnostico.setLineWrap(true);
                    diagnostico.setWrapStyleWord(true);
                    selector(p, "Diagnostico (borrador)", new
                            JScrollPane(diagnostico));
                    var indicaciones = campo(p, "Indicaciones", "");
                    BorradorConsulta borrador = new BorradorConsulta();
                    HistorialBorrador cambios = new HistorialBorrador();
                    JButton punto = new JButton("Guardar punto del borrador");
                    JButton restaurar = new JButton("Restaurar punto anterior");
                    p.add(punto);
                    p.add(restaurar);
                    punto.addActionListener(e -> {
                        borrador.editar(diagnostico.getText());
                        cambios.guardar(borrador);
                    });
                    restaurar.addActionListener(e -> {
                        if (cambios.restaurar(borrador)) {
                            diagnostico.setText(borrador.texto());
                        } else {
                            mensaje("No hay puntos guardados.");
                        }
                    });
                    guardar = () -> {
                        long a = elegido(m);
                        long b = elegido(v);
                        String c = motivo.getText();
                        String d1 = diagnostico.getText();
                        String e1 = indicaciones.getText();
                        return () -> {
                            consultas.consulta(a, b, c, d1, e1);
                            return true;
                        };
                    };
                }
            default ->
                throw new IllegalArgumentException(tipo);
        }
        JButton aceptar = boton("Guardar");
        JButton cancelar = new JButton("Cancelar");
        p.add(cancelar);
        p.add(aceptar);
        cancelar.addActionListener(e -> d.dispose());
        aceptar.addActionListener(e -> {
            // Swing se lee en EDT; el servicio se ejecuta en segundo plano
            // con valores capturados.
            try {
                Callable<Boolean> operacion = guardar.get();
                aceptar.setEnabled(false);
                tarea(operacion, ok -> {
                    d.dispose();
                    mensaje("Registro guardado.");
                }, () -> aceptar.setEnabled(true));
            } catch (Exception ex) {
                error(ex);
            }
        });
        d.add(VistasAdaptables.desplazar(p));
        d.pack();
        Ventanas.ajustar(d, DIMENSION_VENTANA_760, Math.min(LIMITE_MIN_760,
                Math.max(LIMITE_MAX_340, d.getHeight())));
        d.setLocationRelativeTo(ventana);
        d.setVisible(true);
    }

    /**
     * Ejecuta la operacion de atender cita.
     * @param id Identificador persistente del registro
     */
    private void atenderCita(final long id) {
        JPanel p = new JPanel(new GridLayout(0, 1, ESPACIO_LAYOUT_8,
                ESPACIO_LAYOUT_8));
        JTextArea dx = new JTextArea(DIMENSION_TEXTO_4, DIMENSION_TEXTO_40);
        JTextArea indicaciones = new JTextArea(DIMENSION_TEXTO_4,
                DIMENSION_TEXTO_40);
        p.add(new JLabel("Diagnostico"));
        p.add(new JScrollPane(dx));
        p.add(new JLabel("Indicaciones"));
        p.add(new JScrollPane(indicaciones));
        if (JOptionPane.showConfirmDialog(ventana, p,
                "Registrar atencion de cita #" + id, JOptionPane
                .OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        String diagnostico = dx.getText();
        String in = indicaciones.getText();
        tarea(() -> agenda.atender(id, diagnostico, in), consulta ->
                mensaje("Consulta #" + consulta
                + " guardada y cita atendida."));
    }

    /**
     * Ejecuta la operacion de texto.
     * @param filas Filas
     * @return resultado de la operacion
     */
    private String texto(final List<Map<String, Object>> filas) {
        StringBuilder s = new StringBuilder();
        for (var f : filas) {
            f.forEach((k, v) -> s.append(k).append(": ").append(v == null ? ""
                    : v).append('\n'));
            s.append('\n');
        }
        return s.isEmpty() ? "Sin registros." : s.toString();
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

    /**
     * Ejecuta la operacion de cargar filas.
     * @param modelo Modelo
     * @param nombre Nombre utilizado para identificar el registro
     */
    private void cargarFilas(final DefaultTableModel modelo, final String
            nombre) {
        tarea(() -> servicio.listar(nombre), filas -> {
            String[] cols = switch (nombre) {
                case "Propietarios" ->
                    new String[] {"id", "dni", "nombres", "telefono" };
                case "Mascotas" ->
                    new String[] {"id", "nombre", "especie", "raza",
                            "propietario" };
                case "Agenda" ->
                    new String[] {"id", "fecha", "mascota", "veterinario",
                            "motivo", "estado" };
                case "Membresias" ->
                    new String[] {"id", "propietario", "plan", "descuento",
                            "inicio", "vencimiento", "estado" };
                case "Vacunaciones" ->
                    new String[] {"id", "mascota", "vacuna", "aplicacion",
                            "proxima_dosis", "lote" };
                default ->
                    new String[] {"id", "fecha", "mascota", "veterinario",
                            "motivo", "diagnostico", "indicaciones" };
            };
            modelo.setColumnIdentifiers(cols);
            for (var f : filas) {
                modelo.addRow(Arrays.stream(cols).map(f::get).toArray());
            }
        });
    }

    /**
     * Ejecuta la operacion de acciones agenda.
     * @param nombre Nombre utilizado para identificar el registro
     * @param acciones Acciones
     * @param tabla Tabla
     * @param recepcion Recepcion
     */
    private void accionesAgenda(final String nombre, final JPanel acciones,
            final JTable tabla, final boolean recepcion) {
        if (nombre.equals("Agenda")) {
            for (AccionCita accion : AccionCita.values()) {
                if ((accion == AccionCita.ATENDER) && sesion.rol() == Rol
                        .RECEPCION) {
                    continue;
                }
                if (!(accion == AccionCita.ATENDER) && !recepcion) {
                    continue;
                }
                JButton b = new JButton(accion.name().toLowerCase(Locale.ROOT));
                acciones.add(b);
                b.addActionListener(e -> {
                    long id = idSeleccionado(tabla);
                    if (id < 0) {
                        return;
                    }
                    if ((accion == AccionCita.ATENDER)) {
                        atenderCita(id);
                        return;
                    }
                    if ((accion == AccionCita.CANCELAR) && JOptionPane
                            .showConfirmDialog(ventana,
                            "Cancelar la cita seleccionada?", "Confirmar",
                            JOptionPane.YES_NO_OPTION) != JOptionPane
                            .YES_OPTION) {
                        return;
                    }
                    tarea(() -> {
                        invocador.ejecutar(new CambiarCita(agenda, id, accion));
                        return true;
                    }, ok -> mensaje("Estado actualizado."));
                });
            }
        }
    }
}

