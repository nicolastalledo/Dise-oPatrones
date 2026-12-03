package com.vetcuida.ui;

import java.util.concurrent.ExecutionException;

import com.vetcuida.model.Mascota;
import com.vetcuida.model.Propietario;
import com.vetcuida.model.Rol;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.EdadMascota;
import com.vetcuida.service.IdentificacionService;
import com.vetcuida.service.PacientesService;
import com.vetcuida.ui.component.CampoFecha;
import com.vetcuida.ui.component.Formulario;
import com.vetcuida.ui.component.Ventanas;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.GridLayout;
import java.awt.Window;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Pattern;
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
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;

/**
 * Pantallas de pacientes: captura datos en EDT y delega reglas al servicio
 * tipado.
 */
public final class PanelPacientes extends JPanel {

    /**
     * Valor de dimension texto 50.
     */
    private static final int DIMENSION_TEXTO_50 = 50;

    /**
     * Valor de dimension texto 15.
     */
    private static final int DIMENSION_TEXTO_15 = 15;

    /**
     * Valor de dimension ventana 440.
     */
    private static final int DIMENSION_VENTANA_440 = 440;

    /**
     * Valor de dimension ventana 700.
     */
    private static final int DIMENSION_VENTANA_700 = 700;

    /**
     * Valor de dimension ventana 760.
     */
    private static final int DIMENSION_VENTANA_760 = 760;

    /**
     * Valor de margen 22.
     */
    private static final int MARGEN_22 = 22;

    /**
     * Valor de espacio layout 14.
     */
    private static final int ESPACIO_LAYOUT_14 = 14;

    /**
     * Valor de columnas campo 25.
     */
    private static final int COLUMNAS_CAMPO_25 = 25;

    /**
     * Valor de limite set preferred width 170.
     */
    private static final int LIMITE_SET_PREFERRED_WIDTH_170 = 170;

    /**
     * Valor de limite set preferred width 55.
     */
    private static final int LIMITE_SET_PREFERRED_WIDTH_55 = 55;

    /**
     * Valor de altura fila 32.
     */
    private static final int ALTURA_FILA_32 = 32;

    /**
     * Valor de espacio layout 7.
     */
    private static final int ESPACIO_LAYOUT_7 = 7;

    /**
     * Valor de espacio layout 3.
     */
    private static final int ESPACIO_LAYOUT_3 = 3;

    /**
     * Valor de espacio layout 8.
     */
    private static final int ESPACIO_LAYOUT_8 = 8;

    /**
     * Valor de espacio layout 12.
     */
    private static final int ESPACIO_LAYOUT_12 = 12;

    /**
     * Valor de espacio layout 10.
     */
    private static final int ESPACIO_LAYOUT_10 = 10;

    /**
     * Servicio.
     */
    private final PacientesService servicio;

    /**
     * Identificacion.
     */
    private final IdentificacionService identificacion;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Mascotas.
     */
    private final boolean mascotas;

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
     * Ver historial.
     */
    private final Consumer<Long> verHistorial;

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
     * @param valorServicio Valor servicio
     * @param valorIdentificacion Valor identificacion
     * @param valorSesion Valor sesion
     * @param valorMascotas Valor mascotas
     * @param valorVerHistorial Valor ver historial
     */
    public PanelPacientes(final PacientesService valorServicio, final
            IdentificacionService valorIdentificacion, final Sesion
            valorSesion, final boolean valorMascotas, final Consumer<Long>
            valorVerHistorial) {
        super(new BorderLayout(ESPACIO_LAYOUT_10, ESPACIO_LAYOUT_12));
        this.servicio = valorServicio;
        this.identificacion = valorIdentificacion;
        this.sesion = valorSesion;
        this.mascotas = valorMascotas;
        this.verHistorial = valorVerHistorial;
        setOpaque(false);
        JPanel cabecera = new JPanel(new BorderLayout(ESPACIO_LAYOUT_10,
                ESPACIO_LAYOUT_8));
        cabecera.setOpaque(false);
        JTextField buscar = new JTextField();
        JPanel filtro = new JPanel(new BorderLayout(ESPACIO_LAYOUT_8, 0));
        filtro.setOpaque(false);
        filtro.add(new JLabel("Buscar:"), BorderLayout.WEST);
        filtro.add(buscar);
        cabecera.add(filtro);
        JPanel acciones = new JPanel(new GridLayout(0, ESPACIO_LAYOUT_3,
                ESPACIO_LAYOUT_7, ESPACIO_LAYOUT_7));
        acciones.setOpaque(false);
        if (valorSesion.rol() != Rol.VETERINARIO) {
            JButton nuevo = new JButton("Registrar");
            JButton editar = new JButton("Editar seleccionado");
            acciones.add(nuevo);
            acciones.add(editar);
            nuevo.addActionListener(e -> abrir(null));
            editar.addActionListener(e -> {
                Long id = seleccion();
                if (id != null) {
                    abrir(id);
                }
            });
        }
        JButton detalle = new JButton("Ver ficha");
        acciones.add(detalle);
        detalle.addActionListener(e -> {
            Long id = seleccion();
            if (id != null) {
                detalle(id);
            }
        });
        if (valorMascotas && valorSesion.rol() != Rol.RECEPCION) {
            JButton historial = new JButton("Historial clinico");
            acciones.add(historial);
            historial.addActionListener(e -> {
                Long id = seleccion();
                if (id != null) {
                    verHistorial.accept(id);
                }
            });
        }
        if (valorMascotas) {
            JButton buscarChip = new JButton("Buscar chip");
            acciones.add(buscarChip);
            buscarChip.addActionListener(e -> {
                String numero = JOptionPane.showInputDialog(this,
                        "Numero del microchip (registro " + "manual de "
                        + "15 digitos):");
                if (numero == null) {
                    return;
                }
                async(() -> valorIdentificacion.buscar(numero), encontrada -> {
                    if (encontrada.isEmpty()) {
                        JOptionPane.showMessageDialog(this,
                                "No hay una mascota con ese " + "numero en "
                                + "esta base local.");
                        return;
                    }
                    buscar.setText("");
                    long id = encontrada.get().getId();
                    for (int i = 0; i < modelo.getRowCount(); i++) {
                        if (((Number) modelo.getValueAt(i, 0)).longValue()
                                == id) {
                            int fila = tabla.convertRowIndexToView(i);
                            if (fila >= 0) {
                                tabla.setRowSelectionInterval(fila, fila);
                                tabla.scrollRectToVisible(tabla
                                        .getCellRect(fila, 0, true));
                            }
                            break;
                        }
                    }
                    detalle(id);
                }, () -> {
                });
            });
            if (valorSesion.rol() != Rol.VETERINARIO) {
                JButton chip = new JButton("Identificacion opcional");
                acciones.add(chip);
                chip.addActionListener(e -> {
                    Long id = seleccion();
                    if (id != null) {
                        identificar(id);
                    }
                });
            }
        }
        cabecera.add(acciones, BorderLayout.SOUTH);
        add(cabecera, BorderLayout.NORTH);
        tabla.setRowHeight(ALTURA_FILA_32);
        tabla.setAutoCreateRowSorter(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        add(new JScrollPane(tabla));
        configurarBusqueda(buscar);
        add(new JLabel(valorMascotas ? "Nacimiento desconocido: deje "
                + "la fecha " + "vacia. La edad se calcula al " + "consultar."
                : "Correo, domicilio y distrito son "
                + "opcionales. Use Editar para " + "completar "
                + "registros anteriores."), BorderLayout.SOUTH);
        cargar();
    }

    /**
     * Ejecuta la operacion de seleccion.
     * @return resultado de la operacion
     */
    private Long seleccion() {
        int r = tabla.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una fila.");
            return null;
        }
        return ((Number) modelo.getValueAt(tabla.convertRowIndexToModel(r),
                0)).longValue();
    }

    /**
     * Ejecuta la operacion de cargar.
     */
    private void cargar() {
        async(() -> {
            List<Propietario> ps = servicio.propietarios();
            Map<Long, String> nombres = new HashMap<>();
            ps.forEach(p -> nombres.put(p.getId(), p.getNombres()));
            List<Object[]> filas = new ArrayList<>();
            Map<Long, String> chips = new HashMap<>();
            if (mascotas) {
                identificacion.chips().forEach(c -> chips.put(c
                        .getMascotaId(), c.getNumero()));
            }
            if (mascotas) {
                for (Mascota m : servicio.mascotas()) {
                    filas.add(new Object[] {m.getId(), m.getNombre(), m
                            .getEspecieVisible(), m.getRaza(), m
                            .getNacimiento(), EdadMascota.describir(m
                            .getNacimiento(), m.isNacimientoEstimado(),
                            LocalDate.now()), m.getSexo(), m.getPeso(),
                            nombres.get(m.getPropietarioId()), chips
                            .getOrDefault(m.getId(), "") });
                }
            } else {
                for (Propietario p : ps) {
                    filas.add(new Object[] {p.getId(), p.getDni(), p
                            .getNombres(), p.getTelefono(), p.getCorreo(), p
                            .getDireccion(), p.getDistrito() });
                }
            }
            return filas;
        }, filas -> {
            modelo.setColumnIdentifiers(mascotas ? new String[] {"ID",
                    "Nombre", "Especie", "Raza", "Nacimiento", "Edad", "Sexo",
                    "Peso kg", "Propietario", "Chip opcional" } : new String[]
                    {"ID", "DNI", "Nombres", "Telefono", "Correo",
                    "Domicilio", "Distrito" });
            modelo.setRowCount(0);
            filas.forEach(modelo::addRow);
            for (int i = 0; i < tabla.getColumnCount(); i++) {
                tabla.getColumnModel().getColumn(i).setPreferredWidth(i == 0
                        ? LIMITE_SET_PREFERRED_WIDTH_55
                        : LIMITE_SET_PREFERRED_WIDTH_170);
            }
        }, () -> {
        });
    }

    /**
     * Datos inmutables de edicion.
     * @param propietario Propietario
     * @param mascota Mascota
     * @param propietarios Propietarios
     */
    private record Edicion(Propietario propietario, Mascota mascota,
            List<Propietario> propietarios) {
    }

    /**
     * Ejecuta la operacion de abrir.
     * @param id Identificador persistente del registro
     */
    private void abrir(final Long id) {
        async(() -> new Edicion(!mascotas ? (id == null ? new Propietario()
                : servicio.propietario(id)) : null, mascotas ? (id == null
                        ? new
                Mascota() : servicio.mascota(id)) : null, mascotas ? servicio
                .propietarios() : List.of()), this::formulario, () -> {
        });
    }

    /**
     * Ejecuta la operacion de campo.
     * @param p P
     * @param etiqueta Etiqueta
     * @param valor Valor
     * @return resultado de la operacion
     */
    private JTextField campo(final JPanel p, final String etiqueta, final
            Object valor) {
        JTextField t = new JTextField(Objects.toString(valor, ""),
                COLUMNAS_CAMPO_25);
        p.add(new JLabel(etiqueta));
        p.add(t);
        return t;
    }

    /**
     * Ejecuta la operacion de formulario.
     * @param datos Acceso JDBC compartido y contexto transaccional
     */
    private void formulario(final Edicion datos) {
        Window padre = SwingUtilities.getWindowAncestor(this);
        boolean editando = mascotas ? datos.mascota().getId() != null : datos
                .propietario().getId() != null;
        JDialog d = new JDialog(padre, (editando ? "Editar " : "Registrar ")
                + (mascotas ? "mascota" : "propietario"), Dialog.ModalityType
                .APPLICATION_MODAL);
        JPanel campos = new JPanel(new GridLayout(0, 2, ESPACIO_LAYOUT_14,
                ESPACIO_LAYOUT_12));
        campos.setBorder(BorderFactory.createEmptyBorder(MARGEN_22, MARGEN_22,
                MARGEN_22, MARGEN_22));
        Supplier<Callable<Long>> guardar;
        if (!mascotas) {
            var p = datos.propietario();
            var dni = campo(campos, "DNI *", p.getDni());
            var nombre = campo(campos, "Nombres y apellidos *", p.getNombres());
            var telefono = campo(campos, "Telefono *", p.getTelefono());
            var correo = campo(campos, "Correo electronico", p.getCorreo());
            var direccion = campo(campos, "Domicilio", p.getDireccion());
            var distrito = campo(campos, "Distrito", p.getDistrito());
            guardar = () -> {
                var copia = new Propietario();
                copia.setId(p.getId());
                copia.setDni(dni.getText());
                copia.setNombres(nombre.getText());
                copia.setTelefono(telefono.getText());
                copia.setCorreo(correo.getText());
                copia.setDireccion(direccion.getText());
                copia.setDistrito(distrito.getText());
                return () -> servicio.guardar(copia);
            };
        } else {
            guardar = prepararMascota(datos, campos);
        }
        JPanel acciones = new JPanel(new GridLayout(0, ESPACIO_LAYOUT_3,
                ESPACIO_LAYOUT_7, ESPACIO_LAYOUT_7));
        JButton cancelar = new JButton("Cancelar");
        JButton aceptar = new JButton("Guardar");
        acciones.add(cancelar);
        acciones.add(aceptar);
        cancelar.addActionListener(e -> d.dispose());
        aceptar.addActionListener(e -> {
            try {
                Callable<Long> trabajo = guardar.get();
                aceptar.setEnabled(false);
                cancelar.setEnabled(false);
                d.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
                async(trabajo, id -> {
                    d.dispose();
                    cargar();
                    JOptionPane.showMessageDialog(this, "Datos guardados.");
                }, () -> {
                    aceptar.setEnabled(true);
                    cancelar.setEnabled(true);
                    d.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
                });
            } catch (Exception ex) {
                error(ex);
            }
        });
        d.add(new JScrollPane(campos), BorderLayout.CENTER);
        d.add(acciones, BorderLayout.SOUTH);
        Ventanas.ajustar(d, DIMENSION_VENTANA_760, mascotas
                ? DIMENSION_VENTANA_700 : DIMENSION_VENTANA_440);
        d.setLocationRelativeTo(padre);
        d.setVisible(true);
    }

    /**
     * Ejecuta la operacion de detalle.
     * @param id Identificador persistente del registro
     */
    private void detalle(final long id) {
        async(() -> {
            if (!mascotas) {
                var p = servicio.propietario(id);
                return "DNI: " + p.getDni() + "\nNombre: " + p.getNombres()
                        + "\nTelefono: " + p.getTelefono() + "\nCorreo: " + p
                        .getCorreo() + "\nDomicilio: " + p.getDireccion()
                        + "\nDistrito: " + p.getDistrito();
            }
            var m = servicio.mascota(id);
            String chip = identificacion.chip(id).map(c -> c.getNumero())
                    .orElse("No registrado");
            return "Chip opcional: " + chip + "\nNombre: " + m.getNombre()
                    + "\nEspecie: " + m.getEspecieVisible() + "\nRaza: " + m
                    .getRaza() + "\nNacimiento: " + Objects.toString(m
                    .getNacimiento(), "No registrado") + "\nEdad: "
                    + EdadMascota.describir(m.getNacimiento(), m
                    .isNacimientoEstimado(), LocalDate.now()) + "\nSexo: " + m
                    .getSexo() + "\nPeso kg: " + Objects.toString(m.getPeso(),
                    "No registrado") + "\nColor: " + m.getColor()
                    + "\nEsterilizacion: " + (m.isEsterilizado() ? "Confirmada"
                    : "No confirmada") + "\nAlergias: " + m.getAlergias()
                    + "\nObservaciones: " + m.getObservaciones();
        }, texto -> {
            JTextArea area = new JTextArea(texto, DIMENSION_TEXTO_15,
                    DIMENSION_TEXTO_50);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Ficha", JOptionPane.INFORMATION_MESSAGE);
        }, () -> {
        });
    }

    /**
     * Ejecuta la operacion de identificar.
     * @param id Identificador persistente del registro
     */
    private void identificar(final long id) {
        async(() -> identificacion.chip(id), actual -> {
            var f = new Formulario();
            var numero = f.texto("Numero manual (15 digitos)");
            numero.setText(actual.map(c -> c.getNumero()).orElse(""));
            var fecha = f.fecha("Implantacion (si se conoce)", actual.map(c ->
                    c.getFechaImplantacion()).orElse(null));
            f.agregar("Alcance", new JLabel("Opcional. No realiza escaneo "
                    + "ni consulta " + "registros externos."));
            f.mostrar(this, "Identificacion de la mascota", () -> {
                String n = numero.getText();
                LocalDate d = fecha.fecha();
                return () -> {
                    identificacion.guardar(id, n, d);
                    return true;
                };
            }, this::cargar);
        }, () -> {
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
     * @param fallo Fallo
     */
    private <T> void async(final Callable<T> trabajo, final Consumer<T> ok,
            final Runnable fallo) {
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
                    fallo.run();
                } catch (ExecutionException | RuntimeException ex) {
                    fallo.run();
                    error(ex);
                }
            }
        }.execute();
    }

    /**
     * Ejecuta la operacion de preparar mascota.
     * @param datos Acceso JDBC compartido y contexto transaccional
     * @param campos Campos
     * @return resultado de la operacion
     */
    private Supplier<Callable<Long>> prepararMascota(final Edicion datos,
            final JPanel campos) {
        var m = datos.mascota();
        JComboBox<Opcion> propietario = new JComboBox<>();
        for (var p : datos.propietarios()) {
            propietario.addItem(new Opcion(p.getId(), p.getNombres() + " - "
                    + p.getDni()));
        }
        for (int i = 0; i < propietario.getItemCount(); i++) {
            if (Objects.equals(propietario.getItemAt(i).id(), m
                    .getPropietarioId())) {
                propietario.setSelectedIndex(i);
            }
        }
        campos.add(new JLabel("Propietario *"));
        campos.add(propietario);
        var nombre = campo(campos, "Nombre *", m.getNombre());
        JComboBox<String> especie = new JComboBox<>(new String[] {"PERRO",
                "GATO", "OTRO" });
        if (m.getEspecie() != null) {
            especie.setSelectedItem(m.getEspecie());
        }
        campos.add(new JLabel("Especie *"));
        campos.add(especie);
        var especieDetalle = campo(campos, "Indique especie si eligio Otro", m
                .getEspecieDetalle());
        especieDetalle.setEnabled("OTRO".equals(especie.getSelectedItem()));
        especie.addActionListener(e -> especieDetalle
                .setEnabled("OTRO".equals(especie.getSelectedItem())));
        var raza = campo(campos, "Raza", m.getRaza());
        var fecha = CampoFecha.agregar(campos, "Nacimiento (AAAA-MM-DD)", m
                .getNacimiento(), false);
        JCheckBox estimado = new JCheckBox("Fecha de nacimiento aproximada", m
                .isNacimientoEstimado());
        campos.add(new JLabel("Si la fecha no se conoce, " + "dejar vacia"));
        campos.add(estimado);
        JLabel edad = new JLabel(EdadMascota.describir(m.getNacimiento(), m
                .isNacimientoEstimado(), LocalDate.now()));
        campos.add(new JLabel("Edad calculada"));
        campos.add(edad);
        Runnable actualizar = () -> {
            try {
                edad.setText(EdadMascota.describir(fecha.getText().isBlank()
                        ? null : LocalDate.parse(fecha.getText().strip()),
                        estimado.isSelected(), LocalDate.now()));
            } catch (Exception e) {
                edad.setText("Revise la fecha");
            }
        };
        fecha.getDocument().addDocumentListener(new DocumentListener() {

            /**
             *  Ejecuta la operacion de insert update.
             *  @param e E
             * @implSpec Las subclases conservan el
             * contrato del caso de uso.
             */
            public void insertUpdate(final DocumentEvent e) {
                actualizar.run();
            }

            /**
             *  Ejecuta la operacion de remove update.
             *  @param e E
             * @implSpec Las subclases conservan el
             * contrato del caso de uso.
             */
            public void removeUpdate(final DocumentEvent e) {
                actualizar.run();
            }

            /**
             *  Ejecuta la operacion de changed update.
             *  @param e E
             * @implSpec Las subclases conservan el
             * contrato del caso de uso.
             */
            public void changedUpdate(final DocumentEvent e) {
                actualizar.run();
            }
        });
        estimado.addActionListener(e -> actualizar.run());
        JComboBox<String> sexo = new JComboBox<>(new String[] {
                "NO REGISTRADO", "MACHO", "HEMBRA" });
        if (m.getSexo() != null && !m.getSexo().isBlank()) {
            sexo.setSelectedItem(m.getSexo());
        }
        campos.add(new JLabel("Sexo"));
        campos.add(sexo);
        var peso = campo(campos, "Peso kg (opcional)", m.getPeso());
        var color = campo(campos, "Color", m.getColor());
        JCheckBox esterilizado = new JCheckBox("Esterilizacion confirmada", m
                .isEsterilizado());
        campos.add(new JLabel("Esterilizacion (sin marcar: no "
                + "confirmada)"));
        campos.add(esterilizado);
        var alergias = campo(campos, "Alergias conocidas", m.getAlergias());
        var obs = campo(campos, "Observaciones", m.getObservaciones());
        return () -> {
            var opcion = (Opcion) propietario.getSelectedItem();
            if (opcion == null) {
                throw new
                        IllegalArgumentException(
                                "Registre un propietario antes "
                                + "de la mascota.");
            }
            var copia = new Mascota();
            copia.setId(m.getId());
            copia.setPropietarioId(opcion.id());
            copia.setNombre(nombre.getText());
            copia.setEspecie(especie.getSelectedItem().toString());
            copia.setEspecieDetalle(especieDetalle.getText());
            copia.setRaza(raza.getText());
            copia.setNacimiento(fecha.getText().isBlank() ? null : LocalDate
                    .parse(fecha.getText().strip()));
            copia.setNacimientoEstimado(estimado.isSelected());
            copia.setSexo(sexo.getSelectedItem().toString());
            copia.setPeso(peso.getText().isBlank() ? null
                    : new
                    BigDecimal(peso.getText().strip().replace(',', '.')));
            copia.setColor(color.getText());
            copia.setEsterilizado(esterilizado.isSelected());
            copia.setAlergias(alergias.getText());
            copia.setObservaciones(obs.getText());
            return () -> servicio.guardar(copia);
        };
    }

    /**
     * Ejecuta la operacion de configurar busqueda.
     * @param buscar Buscar
     */
    private void configurarBusqueda(final JTextField buscar) {
        buscar.getDocument().addDocumentListener(new DocumentListener() {

            /**
             * Ejecuta la operacion de filtrar.
             */
            private void filtrar() {
                @SuppressWarnings("unchecked")
                var sorter = (TableRowSorter<TableModel>) tabla.getRowSorter();
                sorter.setRowFilter(buscar.getText().isBlank() ? null
                        : RowFilter.regexFilter("(?iu)" + Pattern.quote(buscar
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
    }
}

