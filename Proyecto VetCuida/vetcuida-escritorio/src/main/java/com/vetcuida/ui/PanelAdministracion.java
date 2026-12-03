package com.vetcuida.ui;

import java.util.concurrent.ExecutionException;

import com.vetcuida.model.ClinicaVeterinaria;
import com.vetcuida.model.Rol;
import com.vetcuida.service.CatalogosService;
import com.vetcuida.service.ClinicaConfiguracionService;
import com.vetcuida.service.ProfesionalesService;
import com.vetcuida.service.RespaldoService;
import com.vetcuida.service.UsuariosService;
import com.vetcuida.ui.component.Formulario;
import com.vetcuida.ui.component.VistasAdaptables;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/**
 * Componente de panel administracion.
 */
public final class PanelAdministracion extends JPanel {

    /**
     * Valor de columnas campo 24.
     */
    private static final int COLUMNAS_CAMPO_24 = 24;

    /**
     * Valor de limite get value at 3.
     */
    private static final int LIMITE_GET_VALUE_AT_3 = 3;

    /**
     * Valor de altura fila 32.
     */
    private static final int ALTURA_FILA_32 = 32;

    /**
     * Valor de espacio layout 3.
     */
    private static final int ESPACIO_LAYOUT_3 = 3;

    /**
     * Valor de espacio layout 7.
     */
    private static final int ESPACIO_LAYOUT_7 = 7;

    /**
     * Valor de espacio layout 10.
     */
    private static final int ESPACIO_LAYOUT_10 = 10;

    /**
     * Usuarios.
     */
    private final UsuariosService usuarios;

    /**
     * Catalogos.
     */
    private final CatalogosService catalogos;

    /**
     * Respaldo.
     */
    private final RespaldoService respaldo;

    /**
     * Configuracion.
     */
    private final ClinicaConfiguracionService configuracion;

    /**
     * Profesionales.
     */
    private final ProfesionalesService profesionales;

    /**
     * Modelo.
     */
    private final DefaultTableModel modelo = new DefaultTableModel(new
            String[] {"ID", "Usuario", "Rol", "Activo" }, 0) {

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
     * @param valorUsuarios Valor usuarios
     * @param valorCatalogos Valor catalogos
     * @param valorRespaldo Valor respaldo
     * @param valorConfiguracion Valor configuracion
     * @param valorProfesionales Valor profesionales
     */
    public PanelAdministracion(final UsuariosService valorUsuarios, final
            CatalogosService valorCatalogos, final RespaldoService
            valorRespaldo, final ClinicaConfiguracionService
            valorConfiguracion, final ProfesionalesService valorProfesionales) {
        super(new BorderLayout(ESPACIO_LAYOUT_10, ESPACIO_LAYOUT_10));
        this.usuarios = valorUsuarios;
        this.catalogos = valorCatalogos;
        this.respaldo = valorRespaldo;
        this.configuracion = valorConfiguracion;
        this.profesionales = valorProfesionales;
        setOpaque(false);
        JPanel barra = new JPanel(new GridLayout(0, 2, ESPACIO_LAYOUT_7,
                ESPACIO_LAYOUT_7));
        barra.setOpaque(false);
        JButton nuevo = new JButton("Crear usuario");
        JButton activar = new JButton("Activar / desactivar");
        JButton vacuna = new JButton("Agregar vacuna");
        JButton plan = new JButton("Agregar plan");
        for (var b : List.of(nuevo, activar, vacuna, plan)) {
            barra.add(b);
        }
        JPanel herramientas = new JPanel(new GridLayout(0, 2,
                ESPACIO_LAYOUT_7, ESPACIO_LAYOUT_7));
        JButton editarVacuna = new JButton("Editar vacuna");
        JButton editarPlan = new JButton("Editar plan");
        JButton copia = new JButton("Crear respaldo SQL");
        herramientas.add(editarVacuna);
        herramientas.add(editarPlan);
        herramientas.add(copia);
        editarVacuna.addActionListener(e -> editarCatalogo("Vacunas"));
        editarPlan.addActionListener(e -> editarCatalogo("Planes"));
        copia.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("VetCuida-respaldo-" + LocalDate.now()
                    + ".sql"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                Path destino = fc.getSelectedFile().toPath();
                async(() -> {
                    valorRespaldo.crear(destino);
                    return true;
                }, ok -> JOptionPane.showMessageDialog(this,
                        "Respaldo SQL generado. Conserve el "
                        + "archivo en un lugar privado."));
            }
        });
        JPanel superior = new JPanel(new GridLayout(0, 1));
        superior.add(barra);
        superior.add(herramientas);
        JPanel datosClinica = new JPanel(new GridLayout(0, ESPACIO_LAYOUT_3,
                ESPACIO_LAYOUT_7, ESPACIO_LAYOUT_7));
        JButton datos = new JButton("Datos de clinica");
        JButton vets = new JButton("Veterinarios");
        JButton especialidades = new JButton("Especialidades");
        datosClinica.add(datos);
        datosClinica.add(vets);
        datosClinica.add(especialidades);
        superior.add(datosClinica);
        datos.addActionListener(e -> datosClinica());
        vets.addActionListener(e -> veterinario());
        especialidades.addActionListener(e -> especialidad());
        add(VistasAdaptables.desplazar(superior), BorderLayout.NORTH);
        tabla.setRowHeight(ALTURA_FILA_32);
        tabla.setAutoCreateRowSorter(true);
        add(new JScrollPane(tabla));
        nuevo.addActionListener(e -> usuario());
        activar.addActionListener(e -> {
            if (tabla.getSelectedRow() < 0) {
                JOptionPane.showMessageDialog(this, "Seleccione un usuario.");
                return;
            }
            int fila = tabla.convertRowIndexToModel(tabla.getSelectedRow());
            long id = ((Number) modelo.getValueAt(fila, 0)).longValue();
            boolean activo = Boolean.TRUE.equals(modelo.getValueAt(fila,
                    LIMITE_GET_VALUE_AT_3));
            if (JOptionPane.showConfirmDialog(this, (activo ? "Desactivar"
                    : "Activar") + " el usuario seleccionado?", "Confirmar",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                async(() -> {
                    usuarios.activar(id, !activo);
                    return true;
                }, ok -> cargar());
            }
        });
        vacuna.addActionListener(e -> vacuna());
        plan.addActionListener(e -> plan());
        cargar();
    }

    /**
     * Ejecuta la operacion de cargar.
     */
    private void cargar() {
        async(usuarios::usuarios, filas -> {
            modelo.setRowCount(0);
            for (var f : filas) {
                modelo.addRow(new Object[] {f.get("id"), f.get("nombre"), f
                        .get("rol"), f.get("activo") });
            }
        });
    }

    /**
     * Ejecuta la operacion de campo.
     * @param p P
     * @param label Label
     * @return resultado de la operacion
     */
    private JTextField campo(final JPanel p, final String label) {
        var t = new JTextField(COLUMNAS_CAMPO_24);
        p.add(new JLabel(label));
        p.add(t);
        return t;
    }

    /**
     * Ejecuta la operacion de usuario.
     */
    private void usuario() {
        JPanel p = new JPanel(new GridLayout(0, 2, ESPACIO_LAYOUT_10,
                ESPACIO_LAYOUT_10));
        JTextField usuario = campo(p, "Usuario");
        JTextField nombres = campo(p, "Nombres completos");
        JComboBox<Rol> rol = new JComboBox<>(Rol.values());
        p.add(new JLabel("Rol"));
        p.add(rol);
        JPasswordField clave = new JPasswordField();
        p.add(new JLabel("Clave inicial (8 a 128 caracteres)"));
        p.add(clave);
        if (JOptionPane.showConfirmDialog(this, p, "Crear usuario",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            clave.setText("");
            return;
        }
        String u = usuario.getText();
        String n = nombres.getText();
        Rol r = (Rol) rol.getSelectedItem();
        char[] c = clave.getPassword();
        clave.setText("");
        async(() -> usuarios.crearUsuario(u, n, r, c), id -> {
            cargar();
            JOptionPane.showMessageDialog(this, "Usuario creado.");
        });
    }

    /**
     * Ejecuta la operacion de vacuna.
     */
    private void vacuna() {
        JPanel p = new JPanel(new GridLayout(0, 2, ESPACIO_LAYOUT_10,
                ESPACIO_LAYOUT_10));
        var nombre = campo(p, "Nombre de vacuna");
        JComboBox<String> especie = new JComboBox<>(new String[] {"PERRO",
                "GATO", "OTRO" });
        p.add(new JLabel("Especie"));
        p.add(especie);
        if (JOptionPane.showConfirmDialog(this, p, "Agregar vacuna",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        String n = nombre.getText();
        String e = especie.getSelectedItem().toString();
        async(() -> catalogos.vacuna(n, e), id -> JOptionPane
                .showMessageDialog(this, "Vacuna agregada."));
    }

    /**
     * Ejecuta la operacion de plan.
     */
    private void plan() {
        JPanel p = new JPanel(new GridLayout(0, 2, ESPACIO_LAYOUT_10,
                ESPACIO_LAYOUT_10));
        JTextField nombre = campo(p, "Nombre");
        JTextField descuento = campo(p, "Descuento %");
        JTextField prioridad = campo(p, "Prioridad (0 a 100)");
        if (JOptionPane.showConfirmDialog(this, p, "Agregar plan", JOptionPane
                .OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String n = nombre.getText();
            BigDecimal d = new BigDecimal(descuento.getText().strip()
                    .replace(',', '.'));
            int v = Integer.parseInt(prioridad.getText().strip());
            async(() -> catalogos.plan(n, d, v), id -> JOptionPane
                    .showMessageDialog(this, "Plan agregado."));
        } catch (Exception ex) {
            error(ex);
        }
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
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException | RuntimeException e) {
                    error(e);
                }
            }
        }.execute();
    }

    /**
     * Ejecuta la operacion de editar catalogo.
     * @param tipo Tipo
     */
    private void editarCatalogo(final String tipo) {
        async(() -> catalogos.catalogo(tipo), filas -> {
            if (filas.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Catalogo vacio.");
                return;
            }
            JComboBox<String> opciones = new JComboBox<>(filas.stream().map(f
                    -> "#" + f.get("id") + " - " + f.get("nombre"))
                    .toArray(String[]::new));
            if (JOptionPane.showConfirmDialog(this, opciones, "Seleccione "
                    + tipo, JOptionPane.OK_CANCEL_OPTION) != JOptionPane
                    .OK_OPTION) {
                return;
            }
            var fila = filas.get(opciones.getSelectedIndex());
            long id = ((Number) fila.get("id")).longValue();
            Formulario f = new Formulario();
            var nombre = f.texto("Nombre");
            nombre.setText(fila.get("nombre").toString());
            if (tipo.equals("Vacunas")) {
                JComboBox<String> especie = new JComboBox<>(new String[] {
                        "PERRO", "GATO", "OTRO" });
                especie.setSelectedItem(fila.get("especie"));
                f.agregar("Especie", especie);
                f.mostrar(this, "Editar vacuna", () -> {
                    String n = nombre.getText();
                    String e = especie.getSelectedItem().toString();
                    return () -> {
                        catalogos.editarVacuna(id, n, e);
                        return true;
                    };
                }, () -> JOptionPane.showMessageDialog(this,
                        "Vacuna actualizada."));
            } else {
                var descuento = f.texto("Descuento %");
                descuento.setText(fila.get("descuento").toString());
                var prioridad = f.texto("Prioridad");
                prioridad.setText(fila.get("prioridad").toString());
                f.agregar("Aplicacion", new
                        JLabel("Modifica beneficios de las " + "membresias "
                        + "vigentes de este plan."));
                f.mostrar(this, "Editar plan", () -> {
                    String n = nombre.getText();
                    BigDecimal d = Formulario.decimal(descuento);
                    int p = Integer.parseInt(prioridad.getText().strip());
                    return () -> {
                        catalogos.editarPlan(id, n, d, p);
                        return true;
                    };
                }, () -> JOptionPane.showMessageDialog(this,
                        "Plan actualizado."));
            }
        });
    }

    /**
     * Ejecuta la operacion de datos clinica.
     */
    private void datosClinica() {
        async(configuracion::obtener, c -> {
            var f = new Formulario();
            JTextField nombre = f.texto("Nombre de la clinica");
            JTextField ruc = f.texto("RUC (opcional)");
            JTextField direccion = f.texto("Direccion");
            nombre.setText(c.getNombre());
            ruc.setText(c.getRuc());
            direccion.setText(c.getDireccion());
            f.mostrar(this, "Datos de la clinica", () -> {
                var copia = new ClinicaVeterinaria();
                copia.setNombre(nombre.getText());
                copia.setRuc(ruc.getText());
                copia.setDireccion(direccion.getText());
                return () -> {
                    configuracion.guardar(copia);
                    return true;
                };
            }, () -> JOptionPane.showMessageDialog(this,
                    "Datos actualizados."));
        });
    }

    /**
     * Ejecuta la operacion de especialidad.
     */
    private void especialidad() {
        var f = new Formulario();
        var nombre = f.texto("Nombre");
        var descripcion = f.texto("Descripcion");
        f.mostrar(this, "Agregar especialidad", () -> {
            String n = nombre.getText();
            String d = descripcion.getText();
            return () -> profesionales.especialidad(n, d);
        }, () -> JOptionPane.showMessageDialog(this,
                "Especialidad registrada."));
    }

    /**
     * Ejecuta la operacion de veterinario.
     */
    private void veterinario() {
        async(() -> Map.of("vets", profesionales.veterinarios(),
                "especialidades", profesionales.especialidades()), c -> {
            var filas = c.get("vets");
            if (filas.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Cree primero un usuario con " + "rol veterinario.");
                return;
            }
            JComboBox<String> opciones = new JComboBox<>(filas.stream().map(f
                    -> "#" + f.get("id") + " - " + f.get("nombres"))
                    .toArray(String[]::new));
            if (JOptionPane.showConfirmDialog(this, opciones,
                    "Seleccione veterinario", JOptionPane.OK_CANCEL_OPTION)
                    != JOptionPane.OK_OPTION) {
                return;
            }
            var v = filas.get(opciones.getSelectedIndex());
            long id = ((Number) v.get("id")).longValue();
            var f = new Formulario();
            var nombre = f.texto("Nombres completos");
            var colegiatura = f.texto("Colegiatura (opcional)");
            nombre.setText(v.get("nombres").toString());
            colegiatura.setText(Objects.toString(v.get("colegiatura"), ""));
            var especiales = new ArrayList<Map<String, Object>>();
            especiales.add(Map.of("id", 0L, "nombre", "Sin especialidad"));
            especiales.addAll(c.get("especialidades"));
            var especialidad = f.elegir("Especialidad", especiales);
            for (int i = 0; i < especiales.size(); i++) {
                if (Objects.equals(especiales.get(i).get("id"), v
                        .get("especialidad_id"))) {
                    especialidad.setSelectedIndex(i);
                }
            }
            f.mostrar(this, "Editar profesional", () -> {
                String n = nombre.getText();
                String co = colegiatura.getText();
                long e = Formulario.id(especialidad);
                return () -> {
                    profesionales.actualizar(id, n, co, e == 0 ? null : e);
                    return true;
                };
            }, () -> JOptionPane.showMessageDialog(this,
                    "Profesional actualizado."));
        });
    }
}

