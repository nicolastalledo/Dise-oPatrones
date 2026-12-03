package com.vetcuida.ui;

import com.vetcuida.pattern.observer.EventosClinica;
import com.vetcuida.pattern.proxy.HistorialClinico;
import com.vetcuida.pattern.singleton.ConfiguracionVetCuida;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.AgendaService;
import com.vetcuida.service.AutenticacionService;
import com.vetcuida.service.CatalogosService;
import com.vetcuida.service.ClinicaConfiguracionService;
import com.vetcuida.service.ConsultaDatos;
import com.vetcuida.service.ConsultaService;
import com.vetcuida.service.DocumentosService;
import com.vetcuida.service.IdentificacionService;
import com.vetcuida.service.MembresiasService;
import com.vetcuida.service.PacientesService;
import com.vetcuida.service.PresupuestosService;
import com.vetcuida.service.ProfesionalesService;
import com.vetcuida.service.RespaldoService;
import com.vetcuida.service.SeguimientoPacienteService;
import com.vetcuida.service.UsuariosService;
import com.vetcuida.service.VacunacionService;
import com.vetcuida.ui.component.Formulario;
import com.vetcuida.ui.component.MenuLateral;
import com.vetcuida.ui.component.TareasVista;
import com.vetcuida.ui.component.Ventanas;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import lombok.RequiredArgsConstructor;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Vista Swing. Las reglas y permisos se verifican en servicios, no en botones.
 */
@Component
@RequiredArgsConstructor
public final class VentanaPrincipal {

    /**
     * Valor de dimension texto 60.
     */
    private static final int DIMENSION_TEXTO_60 = 60;

    /**
     * Valor de dimension texto 20.
     */
    private static final int DIMENSION_TEXTO_20 = 20;

    /**
     * Valor de espacio layout 18.
     */
    private static final int ESPACIO_LAYOUT_18 = 18;

    /**
     * Valor de tamano fuente 16.
     */
    private static final int TAMANO_FUENTE_16 = 16;

    /**
     * Valor de margen 20.
     */
    private static final int MARGEN_20 = 20;

    /**
     * Valor de espacio layout 15.
     */
    private static final int ESPACIO_LAYOUT_15 = 15;

    /**
     * Valor de espacio layout 4.
     */
    private static final int ESPACIO_LAYOUT_4 = 4;

    /**
     * Valor de espacio layout 25.
     */
    private static final int ESPACIO_LAYOUT_25 = 25;

    /**
     * Valor de tamano fuente 25.
     */
    private static final int TAMANO_FUENTE_25 = 25;

    /**
     * Valor de margen 18.
     */
    private static final int MARGEN_18 = 18;

    /**
     * Valor de margen 8.
     */
    private static final int MARGEN_8 = 8;

    /**
     * Valor de margen 24.
     */
    private static final int MARGEN_24 = 24;

    /**
     * Valor de margen 22.
     */
    private static final int MARGEN_22 = 22;

    /**
     * Valor de margen 14.
     */
    private static final int MARGEN_14 = 14;

    /**
     * Valor de limite min 620.
     */
    private static final int LIMITE_MIN_620 = 620;

    /**
     * Valor de limite min 930.
     */
    private static final int LIMITE_MIN_930 = 930;

    /**
     * Valor de dimension ventana 760.
     */
    private static final int DIMENSION_VENTANA_760 = 760;

    /**
     * Valor de dimension ventana 1180.
     */
    private static final int DIMENSION_VENTANA_1180 = 1180;

    /**
     * Valor de margen 40.
     */
    private static final int MARGEN_40 = 40;

    /**
     * Valor de columnas campo 22.
     */
    private static final int COLUMNAS_CAMPO_22 = 22;

    /**
     * Valor de tamano fuente 32.
     */
    private static final int TAMANO_FUENTE_32 = 32;

    /**
     * Valor de margen 45.
     */
    private static final int MARGEN_45 = 45;

    /**
     * Valor de margen 35.
     */
    private static final int MARGEN_35 = 35;

    /**
     * Valor de espacio layout 12.
     */
    private static final int ESPACIO_LAYOUT_12 = 12;

    /**
     * Valor de espacio layout 8.
     */
    private static final int ESPACIO_LAYOUT_8 = 8;

    /**
     * Valor de componente rgb 249.
     */
    private static final int COMPONENTE_RGB_249 = 249;

    /**
     * Valor de componente rgb 247.
     */
    private static final int COMPONENTE_RGB_247 = 247;

    /**
     * Valor de componente rgb 244.
     */
    private static final int COMPONENTE_RGB_244 = 244;

    /**
     * Valor de componente rgb 112.
     */
    private static final int COMPONENTE_RGB_112 = 112;

    /**
     * Valor de componente rgb 128.
     */
    private static final int COMPONENTE_RGB_128 = 128;

    /**
     * Valor de componente rgb 76.
     */
    private static final int COMPONENTE_RGB_76 = 76;

    /**
     * Valor de componente rgb 63.
     */
    private static final int COMPONENTE_RGB_63 = 63;

    /**
     * Valor de componente rgb 24.
     */
    private static final int COMPONENTE_RGB_24 = 24;

    /**
     * Seguimiento.
     */
    private final SeguimientoPacienteService seguimiento;

    /**
     * Servicio.
     */
    private final ConsultaDatos servicio;

    /**
     * Pacientes.
     */
    private final PacientesService pacientes;

    /**
     * Identificacion.
     */
    private final IdentificacionService identificacion;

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
     * Presupuestos.
     */
    private final PresupuestosService presupuestos;

    /**
     * Paneles.
     */
    private final PanelFactory paneles;

    /**
     * Respaldo.
     */
    private final RespaldoService respaldo;

    /**
     * Documentos service.
     */
    private final DocumentosService documentosService;

    /**
     * Configuracion.
     */
    private final ClinicaConfiguracionService configuracion;

    /**
     * Profesionales.
     */
    private final ProfesionalesService profesionales;

    /**
     * Usuarios.
     */
    private final UsuariosService usuarios;

    /**
     * Catalogos.
     */
    private final CatalogosService catalogos;

    /**
     * Autenticacion.
     */
    private final AutenticacionService autenticacion;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Publicador de cambios para actualizar las vistas.
     */
    private final EventosClinica eventos;

    /**
     * Historial.
     */
    private final HistorialClinico historial;

    /**
     * Azul.
     */
    private final Color azul = new Color(COMPONENTE_RGB_24, COMPONENTE_RGB_63,
            COMPONENTE_RGB_76);

    /**
     * Verde.
     */
    private final Color verde = new Color(COMPONENTE_RGB_24,
            COMPONENTE_RGB_128, COMPONENTE_RGB_112);

    /**
     * Fondo.
     */
    private final Color fondo = new Color(COMPONENTE_RGB_244,
            COMPONENTE_RGB_247, COMPONENTE_RGB_249);

    /**
     * Ventana propietaria de los dialogos.
     */
    private JFrame ventana;

    /**
     * Contenedor del modulo seleccionado.
     */
    private JPanel contenido;

    /**
     * Identidad.
     */
    private JLabel identidad;

    /**
     * Estado.
     */
    private JLabel estado;

    /**
     * Suscripcion.
     */
    private AutoCloseable suscripcion;

    /**
     * Modulo.
     */
    private String modulo = "Inicio";

    /**
     * Recarga pendiente.
     */
    private boolean recargaPendiente;

    /**
     * Version vista.
     */
    private long versionVista;

    /**
     *  Ejecuta la operacion de mostrar login.
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void mostrarLogin() {
        if (ventana == null) {
            crearVentana();
        }
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(fondo);
        JPanel caja = new JPanel(new GridLayout(0, 1, ESPACIO_LAYOUT_8,
                ESPACIO_LAYOUT_12));
        caja.setBorder(BorderFactory.createEmptyBorder(MARGEN_35, MARGEN_45,
                MARGEN_35, MARGEN_45));
        JLabel titulo = new JLabel("VetCuida", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, TAMANO_FUENTE_32));
        titulo.setForeground(azul);
        caja.add(titulo);
        caja.add(new JLabel("Atencion veterinaria y seguimiento "
                + "preventivo"));
        JTextField usuario = new JTextField("admin", COLUMNAS_CAMPO_22);
        JPasswordField clave = new JPasswordField(COLUMNAS_CAMPO_22);
        caja.add(new JLabel("Usuario"));
        caja.add(usuario);
        caja.add(new JLabel("Clave"));
        caja.add(clave);
        JButton ingresar = boton("Ingresar");
        caja.add(ingresar);
        caja.add(new JLabel("Ingrese con su cuenta de VetCuida."));
        ingresar.addActionListener(e -> {
            String nombre = usuario.getText();
            char[] secreto = clave.getPassword();
            clave.setText("");
            ingresar.setEnabled(false);
            tarea(() -> {
                autenticacion.ingresar(nombre, secreto);
                return true;
            }, ok -> {
                ingresar.setEnabled(true);
                if (sesion.requiereCambioClave()) {
                    mostrarCambioInicial();
                } else {
                    mostrarPrincipal();
                }
            }, () -> ingresar.setEnabled(true));
        });
        panel.add(caja);
        ventana.setContentPane(panel);
        ventana.getRootPane().setDefaultButton(ingresar);
        ventana.revalidate();
        ventana.repaint();
        ventana.setVisible(true);
    }

    /**
     * Ejecuta la operacion de mostrar cambio inicial.
     */
    private void mostrarCambioInicial() {
        JPanel panel = new JPanel(new GridLayout(0, 1, ESPACIO_LAYOUT_12,
                ESPACIO_LAYOUT_12));
        panel.setBorder(BorderFactory.createEmptyBorder(MARGEN_40, MARGEN_40,
                MARGEN_40, MARGEN_40));
        panel.add(new JLabel("Debe cambiar su clave inicial " + "antes de "
                + "utilizar VetCuida."));
        JButton cambiar = boton("Cambiar clave");
        JButton salir = new JButton("Cerrar sesion");
        cambiar.addActionListener(e -> cambiarClave());
        salir.addActionListener(e -> {
            sesion.cerrar();
            versionVista++;
            mostrarLogin();
        });
        panel.add(cambiar);
        panel.add(salir);
        ventana.setContentPane(panel);
        ventana.revalidate();
        ventana.repaint();
    }

    /**
     * Ejecuta la operacion de crear ventana.
     */
    private void crearVentana() {
        ventana = new JFrame(ConfiguracionVetCuida.getInstance().titulo());
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Ventanas.ajustar(ventana, DIMENSION_VENTANA_1180,
                DIMENSION_VENTANA_760);
        ventana.setMinimumSize(new Dimension(Math.min(LIMITE_MIN_930, ventana
                .getWidth()), Math.min(LIMITE_MIN_620, ventana.getHeight())));
        ventana.setLocationRelativeTo(null);
    }

    /**
     * Ejecuta la operacion de mostrar principal.
     */
    private void mostrarPrincipal() {
        JPanel raiz = new JPanel(new BorderLayout());
        var menu = new MenuLateral(sesion.rol(), this::abrir,
                this::cambiarClave, () -> {
            if (suscripcion != null) {
                try {
                    suscripcion.close();
                } catch (Exception e) {
                    LoggerFactory.getLogger(getClass())
                            .debug("Suscripcion cerrada", e);
                }
            }
            versionVista++;
            sesion.cerrar();
            mostrarLogin();
        });
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBorder(BorderFactory.createEmptyBorder(MARGEN_14,
                MARGEN_22, MARGEN_14, MARGEN_22));
        cabecera.setBackground(Color.WHITE);
        identidad = new JLabel(sesion.usuario() + "  |  " + sesion.rol());
        cabecera.add(new JLabel("Sistema de escritorio - "
                + "Clinica veterinaria"), BorderLayout.WEST);
        cabecera.add(identidad, BorderLayout.EAST);
        contenido = new JPanel(new BorderLayout());
        contenido.setBackground(fondo);
        contenido.setBorder(BorderFactory.createEmptyBorder(MARGEN_22,
                MARGEN_24, MARGEN_22, MARGEN_24));
        estado = new JLabel("H2 local persistente  |  " + "Version 1.0.0 - "
                + "edicion academica");
        estado.setBorder(BorderFactory.createEmptyBorder(MARGEN_8, MARGEN_18,
                MARGEN_8, MARGEN_18));
        JPanel centro = new JPanel(new BorderLayout());
        centro.add(cabecera, BorderLayout.NORTH);
        centro.add(contenido, BorderLayout.CENTER);
        centro.add(estado, BorderLayout.SOUTH);
        raiz.add(menu, BorderLayout.WEST);
        raiz.add(centro, BorderLayout.CENTER);
        ventana.setContentPane(raiz);
        ventana.getRootPane().setDefaultButton(null);
        suscripcion = eventos.suscribir(() -> SwingUtilities.invokeLater(() -> {
            if (!recargaPendiente) {
                recargaPendiente = true;
                SwingUtilities.invokeLater(() -> {
                    recargaPendiente = false;
                    if (sesion.rol() != null) {
                        abrir(modulo);
                    }
                });
            }
        }));
        abrir("Inicio");
        ventana.revalidate();
        ventana.repaint();
    }

    /**
     * Ejecuta la operacion de abrir.
     * @param nombre Nombre utilizado para identificar el registro
     */
    private void abrir(final String nombre) {
        if (!modulo.equals(nombre)) {
            versionVista++;
        }
        modulo = nombre;
        contenido.removeAll();
        JLabel titulo = new JLabel(nombre);
        titulo.setFont(new Font("SansSerif", Font.BOLD, TAMANO_FUENTE_25));
        titulo.setForeground(azul);
        JPanel superior = new JPanel(new BorderLayout(ESPACIO_LAYOUT_12,
                ESPACIO_LAYOUT_12));
        superior.setOpaque(false);
        superior.setBorder(BorderFactory.createEmptyBorder(0, 0, MARGEN_18, 0));
        superior.add(titulo, BorderLayout.NORTH);
        contenido.add(superior, BorderLayout.NORTH);
        switch (nombre) {
            case "Inicio" ->
                inicio();
            case "Diagnosticos" ->
                contenido.add(new PanelSeguimiento(seguimiento, servicio,
                        true));
            case "Seguimientos" ->
                contenido.add(new PanelSeguimiento(seguimiento, servicio,
                        false));
            case "Propietarios", "Mascotas" ->
                contenido.add(new PanelPacientes(pacientes, identificacion,
                        sesion, nombre.equals("Mascotas"), id -> tarea(() ->
                        historial.consultar(id), filas ->
                        mostrarTexto("Historial clinico", texto(filas)))));
            case "Recetas", "Medicamentos", "Signos vitales",
                    "Desparasitaciones", "Chips", "Correcciones",
                    "Historial membresias" ->
                contenido.add(paneles.clinico(nombre));
            case "Presupuestos" ->
                presupuesto();
            case "Espera", "Tratamientos", "Proximas dosis",
                    "Presupuestos guardados" ->
                contenido.add(paneles.operaciones(nombre));
            case "Documentos" ->
                documentos();
            case "Administracion" ->
                administracion();
            case "Respaldos" ->
                respaldos();
            default ->
                listado(nombre, superior);
        }
        contenido.revalidate();
        contenido.repaint();
    }

    /**
     * Ejecuta la operacion de inicio.
     */
    private void inicio() {
        JPanel panel = new JPanel(new BorderLayout(ESPACIO_LAYOUT_12,
                ESPACIO_LAYOUT_25));
        panel.setOpaque(false);
        JPanel tarjetas = new JPanel(new GridLayout(1, ESPACIO_LAYOUT_4,
                ESPACIO_LAYOUT_15, 0));
        tarjetas.setOpaque(false);
        tarea(servicio::resumen, resumen -> {
            for (var e : resumen.entrySet()) {
                JPanel t = new JPanel(new BorderLayout());
                t.setBackground(Color.WHITE);
                t.setBorder(BorderFactory.createEmptyBorder(MARGEN_20,
                        MARGEN_14, MARGEN_20, MARGEN_14));
                JLabel n = new JLabel(e.getValue().toString());
                n.setFont(new Font("SansSerif", Font.BOLD, TAMANO_FUENTE_32));
                n.setForeground(verde);
                t.add(n, BorderLayout.CENTER);
                t.add(new JLabel(e.getKey().replace('_', ' ').toUpperCase()),
                        BorderLayout.SOUTH);
                tarjetas.add(t);
            }
            tarjetas.revalidate();
        });
        panel.add(tarjetas, BorderLayout.NORTH);
        JTextArea ayuda = new JTextArea("Bienvenido a VetCuida\n\n1. "
                + "Registre un " + "propietario y su mascota.\n2. "
                + "Programe y " + "confirme una cita.\n3. Registre la "
                + "consulta o vacunacion con el rol "
                + "veterinario.\n4. Consulte el " + "historial y "
                + "emita documentos.\n\nLas membresias "
                + "vigentes aplican descuentos al "
                + "cotizador.\nLos datos permanecen al "
                + "cerrar la aplicacion.\n\nUtilice " + "Proximas "
                + "dosis para revisar vencimientos y "
                + "contactos.\nLa lista de espera " + "prioriza "
                + "urgencias y membresias vigentes.");
        ayuda.setEditable(false);
        ayuda.setFont(new Font("SansSerif", Font.PLAIN, TAMANO_FUENTE_16));
        ayuda.setBorder(BorderFactory.createEmptyBorder(MARGEN_24, MARGEN_24,
                MARGEN_24, MARGEN_24));
        panel.add(new JScrollPane(ayuda), BorderLayout.CENTER);
        contenido.add(panel);
    }

    /**
     * Ejecuta la operacion de listado.
     * @param nombre Nombre utilizado para identificar el registro
     * @param superior Superior
     */
    private void listado(final String nombre, final JPanel superior) {
        new PanelAtencion(servicio, agenda, membresias, consultas, vacunas,
                sesion, historial, ventana, contenido, tareasVista())
                .listado(nombre, superior);
    }

    /**
     * Ejecuta la operacion de presupuesto.
     */
    private void presupuesto() {
        PanelPresupuestos vista = new PanelPresupuestos();
        vista.acciones(seleccion -> tarea(() -> presupuestos.cotizar(seleccion
                .mascota(), seleccion.analisis(), seleccion.curacion()),
                vista::mostrarCotizacion), seleccion -> {
            vista.guardando(true);
            tarea(() -> presupuestos.guardarPresupuesto(seleccion.mascota(),
                    seleccion.analisis(), seleccion.curacion()), numero -> {
                vista.guardando(false);
                mensaje("Presupuesto #" + numero
                        + " guardado con sus detalles. " + "Consulte "
                        + "Presupuestos guardados.");
            }, () -> vista.guardando(false));
        });
        contenido.add(vista, BorderLayout.CENTER);
        tarea(() -> servicio.listar("Mascotas"), vista::cargarMascotas);
    }

    /**
     * Ejecuta la operacion de documentos.
     */
    private void documentos() {
        new PanelDocumentos(servicio, documentosService, ventana, contenido,
                tareasVista()).mostrar();
    }

    /**
     * Ejecuta la operacion de respaldos.
     */
    private void respaldos() {
        JPanel p = new JPanel(new BorderLayout(ESPACIO_LAYOUT_12,
                ESPACIO_LAYOUT_18));
        p.setOpaque(false);
        JTextArea ayuda = new JTextArea("Crear una copia SQL de los datos "
                + "actuales de VetCuida.\n\nElija una "
                + "ubicacion y un nombre nuevo " + "terminado en "
                + ".sql.\nEl respaldo puede " + "generarse sin "
                + "cerrar la aplicacion.\n\nPara " + "recuperar "
                + "datos utilice una base nueva; no "
                + "sobrescriba la base en uso.");
        ayuda.setEditable(false);
        ayuda.setLineWrap(true);
        ayuda.setWrapStyleWord(true);
        ayuda.setFont(new Font("SansSerif", Font.PLAIN, TAMANO_FUENTE_16));
        ayuda.setBorder(BorderFactory.createEmptyBorder(MARGEN_20, MARGEN_20,
                MARGEN_20, MARGEN_20));
        p.add(ayuda);
        JButton guardar = boton("Crear respaldo SQL");
        guardar.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("VetCuida-" + LocalDate.now()
                    + ".sql"));
            if (fc.showSaveDialog(ventana) == JFileChooser.APPROVE_OPTION) {
                Path destino = fc.getSelectedFile().toPath();
                guardar.setEnabled(false);
                tarea(() -> {
                    respaldo.crear(destino);
                    return true;
                }, ok -> {
                    guardar.setEnabled(true);
                    mensaje("Respaldo generado.");
                }, () -> guardar.setEnabled(true));
            }
        });
        p.add(guardar, BorderLayout.SOUTH);
        contenido.add(p);
    }

    /**
     * Ejecuta la operacion de administracion.
     */
    private void administracion() {
        contenido.add(new PanelAdministracion(usuarios, catalogos, respaldo,
                configuracion, profesionales));
    }

    /**
     * Ejecuta la operacion de cambiar clave.
     */
    private void cambiarClave() {
        JPanel p = new JPanel(new GridLayout(0, 2, ESPACIO_LAYOUT_8,
                ESPACIO_LAYOUT_8));
        JPasswordField actual = new JPasswordField();
        JPasswordField nueva = new JPasswordField();
        p.add(new JLabel("Clave actual"));
        p.add(actual);
        p.add(new JLabel("Nueva clave (8 a 128 caracteres)"));
        p.add(nueva);
        if (JOptionPane.showConfirmDialog(ventana, p, "Cambiar mi clave",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
            actual.setText("");
            nueva.setText("");
            return;
        }
        boolean inicial = sesion.requiereCambioClave();
        char[] a = actual.getPassword();
        char[] n = nueva.getPassword();
        actual.setText("");
        nueva.setText("");
        tarea(() -> {
            usuarios.cambiarClave(a, n);
            return true;
        }, ok -> {
            mensaje("Clave actualizada.");
            if (inicial) {
                mostrarPrincipal();
            }
        });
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
     * Ejecuta la operacion de tareas vista.
     * @return resultado de la operacion
     */
    private TareasVista tareasVista() {
        return new TareasVista(ventana, () -> versionVista);
    }

    /**
     * Ejecuta la operacion de tarea.
     * @param <T> tipo de resultado de la operacion
     * @param trabajo Trabajo
     * @param resultado Resultado
     */
    private <T> void tarea(final Callable<T> trabajo, final Consumer<T>
            resultado) {
        tareasVista().ejecutar(trabajo, resultado, () -> {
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
        tareasVista().ejecutar(trabajo, resultado, fallo);
    }
}

