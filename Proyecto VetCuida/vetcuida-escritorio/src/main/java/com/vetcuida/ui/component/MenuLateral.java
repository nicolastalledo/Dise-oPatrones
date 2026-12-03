package com.vetcuida.ui.component;

import com.vetcuida.model.Rol;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;

/**
 * Acordeon de navegacion: contenido desplazable y acciones de sesion fijas.
 */
public final class MenuLateral extends JPanel {

    /**
     * Valor de espacio layout 9.
     */
    private static final int ESPACIO_LAYOUT_9 = 9;

    /**
     * Valor de espacio layout 13.
     */
    private static final int ESPACIO_LAYOUT_13 = 13;

    /**
     * Valor de dimension panel 36.
     */
    private static final int DIMENSION_PANEL_36 = 36;

    /**
     * Valor de dimension panel 210.
     */
    private static final int DIMENSION_PANEL_210 = 210;

    /**
     * Valor de dimension panel 37.
     */
    private static final int DIMENSION_PANEL_37 = 37;

    /**
     * Valor de espacio layout 7.
     */
    private static final int ESPACIO_LAYOUT_7 = 7;

    /**
     * Valor de limite set unit increment 20.
     */
    private static final int LIMITE_SET_UNIT_INCREMENT_20 = 20;

    /**
     * Valor de limite create vertical strut 5.
     */
    private static final int LIMITE_CREATE_VERTICAL_STRUT_5 = 5;

    /**
     * Valor de limite create vertical strut 3.
     */
    private static final int LIMITE_CREATE_VERTICAL_STRUT_3 = 3;

    /**
     * Valor de margen 8.
     */
    private static final int MARGEN_8 = 8;

    /**
     * Valor de margen 4.
     */
    private static final int MARGEN_4 = 4;

    /**
     * Valor de dimension panel 48.
     */
    private static final int DIMENSION_PANEL_48 = 48;

    /**
     * Valor de dimension panel 225.
     */
    private static final int DIMENSION_PANEL_225 = 225;

    /**
     * Valor de dimension panel 44.
     */
    private static final int DIMENSION_PANEL_44 = 44;

    /**
     * Valor de dimension panel 52.
     */
    private static final int DIMENSION_PANEL_52 = 52;

    /**
     * Valor de tamano fuente 12.
     */
    private static final int TAMANO_FUENTE_12 = 12;

    /**
     * Valor de limite create vertical strut 12.
     */
    private static final int LIMITE_CREATE_VERTICAL_STRUT_12 = 12;

    /**
     * Valor de componente rgb 220.
     */
    private static final int COMPONENTE_RGB_220 = 220;

    /**
     * Valor de componente rgb 216.
     */
    private static final int COMPONENTE_RGB_216 = 216;

    /**
     * Valor de componente rgb 185.
     */
    private static final int COMPONENTE_RGB_185 = 185;

    /**
     * Valor de tamano fuente 27.
     */
    private static final int TAMANO_FUENTE_27 = 27;

    /**
     * Valor de espacio layout 6.
     */
    private static final int ESPACIO_LAYOUT_6 = 6;

    /**
     * Valor de margen 12.
     */
    private static final int MARGEN_12 = 12;

    /**
     * Valor de margen 20.
     */
    private static final int MARGEN_20 = 20;

    /**
     * Valor de dimension panel 150.
     */
    private static final int DIMENSION_PANEL_150 = 150;

    /**
     * Valor de dimension panel 230.
     */
    private static final int DIMENSION_PANEL_230 = 230;

    /**
     * Valor de dimension panel 600.
     */
    private static final int DIMENSION_PANEL_600 = 600;

    /**
     * Valor de dimension panel 265.
     */
    private static final int DIMENSION_PANEL_265 = 265;

    /**
     * Valor de espacio layout 12.
     */
    private static final int ESPACIO_LAYOUT_12 = 12;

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
     * Grupos.
     */
    private final Map<String, JPanel> grupos = new LinkedHashMap<>();

    /**
     * Cabeceras.
     */
    private final Map<String, JToggleButton> cabeceras = new LinkedHashMap<>();

    /**
     * Entradas.
     */
    private final Map<String, JButton> entradas = new LinkedHashMap<>();

    /**
     * Grupo de.
     */
    private final Map<String, String> grupoDe = new HashMap<>();

    /**
     * Datos inmutables de entrada.
     * @param etiqueta Etiqueta
     * @param modulo Modulo
     * @param roles Roles
     */
    private record Entrada(String etiqueta, String modulo, Set<Rol> roles) {
    }

    /**
     * Ejecuta la operacion de todos.
     * @param n N
     * @return resultado de la operacion
     */
    private static Entrada todos(final String n) {
        return new Entrada(n, n, Set.of(Rol.values()));
    }

    /**
     * Ejecuta la operacion de clinico.
     * @param n N
     * @return resultado de la operacion
     */
    private static Entrada clinico(final String n) {
        return new Entrada(n, n, Set.of(Rol.ADMINISTRADOR, Rol.VETERINARIO));
    }

    /**
     * Ejecuta la operacion de recepcion.
     * @param n N
     * @return resultado de la operacion
     */
    private static Entrada recepcion(final String n) {
        return new Entrada(n, n, Set.of(Rol.ADMINISTRADOR, Rol.RECEPCION));
    }

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param rol Rol
     * @param navegar Navegar
     * @param clave Clave
     * @param salir Salir
     */
    public MenuLateral(final Rol rol, final Consumer<String> navegar, final
            Runnable clave, final Runnable salir) {
        super(new BorderLayout(0, ESPACIO_LAYOUT_12));
        setBackground(azul);
        setPreferredSize(new Dimension(DIMENSION_PANEL_265,
                DIMENSION_PANEL_600));
        setMinimumSize(new Dimension(DIMENSION_PANEL_230, DIMENSION_PANEL_150));
        setBorder(BorderFactory.createEmptyBorder(MARGEN_20, MARGEN_12,
                MARGEN_12, MARGEN_12));
        JPanel marca = new JPanel(new GridLayout(0, 1, 0, ESPACIO_LAYOUT_6));
        marca.setOpaque(false);
        JLabel titulo = new JLabel("VetCuida");
        titulo.setFont(new Font("SansSerif", Font.BOLD, TAMANO_FUENTE_27));
        titulo.setForeground(Color.WHITE);
        marca.add(titulo);
        JLabel frase = new JLabel("Cuidamos cada historia");
        frase.setForeground(new Color(COMPONENTE_RGB_185, COMPONENTE_RGB_216,
                COMPONENTE_RGB_220));
        marca.add(frase);
        add(marca, BorderLayout.NORTH);
        JPanel opciones = new ContenidoDesplazable();
        opciones.setOpaque(false);
        opciones.setLayout(new BoxLayout(opciones, BoxLayout.Y_AXIS));
        JButton inicio = entrada("Inicio", false);
        entradas.put("Inicio", inicio);
        inicio.addActionListener(e -> {
            seleccionar("Inicio");
            navegar.accept("Inicio");
        });
        opciones.add(inicio);
        opciones.add(Box.createVerticalStrut(LIMITE_CREATE_VERTICAL_STRUT_12));
        LinkedHashMap<String, List<Entrada>> definiciones = new
                LinkedHashMap<>();
        definiciones.put("Pacientes", List.of(todos("Propietarios"),
                todos("Mascotas")));
        definiciones.put("Atencion clinica", List.of(todos("Agenda"),
                recepcion("Espera"), clinico("Consultas"),
                clinico("Signos vitales"), clinico("Tratamientos"),
                clinico("Recetas"), clinico("Medicamentos"),
                clinico("Correcciones"), clinico("Diagnosticos")));
        definiciones.put("Prevencion", List.of(clinico("Vacunaciones"),
                clinico("Desparasitaciones"), clinico("Proximas dosis"),
                clinico("Seguimientos")));
        definiciones.put("Membresias y servicios", List
                .of(recepcion("Membresias"),
                recepcion("Historial membresias"), recepcion("Presupuestos"),
                recepcion("Presupuestos guardados")));
        definiciones.put("Administracion y documentos", List
                .of(todos("Documentos"), new Entrada("Usuarios y catalogos",
                "Administracion", Set.of(Rol.ADMINISTRADOR)), new
                Entrada("Respaldos", "Respaldos", Set.of(Rol.ADMINISTRADOR))));
        definiciones.forEach((nombre, items) -> {
            var visibles = items.stream().filter(i -> i.roles().contains(rol))
                    .toList();
            if (visibles.isEmpty()) {
                return;
            }
            JToggleButton encabezado = new JToggleButton();
            encabezado.getAccessibleContext().setAccessibleName(nombre);
            encabezado.setHorizontalAlignment(SwingConstants.LEFT);
            encabezado.setFont(new Font("SansSerif", Font.BOLD,
                    TAMANO_FUENTE_12));
            encabezado.setFocusPainted(false);
            encabezado.setAlignmentX(LEFT_ALIGNMENT);
            encabezado.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                    DIMENSION_PANEL_52));
            encabezado.setMinimumSize(new Dimension(0, DIMENSION_PANEL_44));
            encabezado.setPreferredSize(new Dimension(DIMENSION_PANEL_225,
                    DIMENSION_PANEL_48));
            JPanel hijos = new JPanel();
            hijos.setOpaque(false);
            hijos.setLayout(new BoxLayout(hijos, BoxLayout.Y_AXIS));
            hijos.setBorder(BorderFactory.createEmptyBorder(MARGEN_4,
                    MARGEN_12, MARGEN_8, 0));
            hijos.setAlignmentX(LEFT_ALIGNMENT);
            hijos.setVisible(false);
            grupos.put(nombre, hijos);
            cabeceras.put(nombre, encabezado);
            actualizarTitulo(nombre);
            for (Entrada item : visibles) {
                JButton boton = entrada(item.etiqueta(), true);
                boton.getAccessibleContext().setAccessibleName(item.modulo());
                entradas.put(item.modulo(), boton);
                grupoDe.put(item.modulo(), nombre);
                boton.addActionListener(e -> {
                    seleccionar(item.modulo());
                    navegar.accept(item.modulo());
                });
                hijos.add(boton);
                hijos.add(Box
                        .createVerticalStrut(LIMITE_CREATE_VERTICAL_STRUT_3));
            }
            encabezado.addActionListener(e -> desplegar(nombre, encabezado
                    .isSelected()));
            opciones.add(encabezado);
            opciones.add(hijos);
            opciones.add(Box
                    .createVerticalStrut(LIMITE_CREATE_VERTICAL_STRUT_5));
        });
        opciones.add(Box.createVerticalGlue());
        JScrollPane scroll = new JScrollPane(opciones, JScrollPane
                .VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane
                .HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar()
                .setUnitIncrement(LIMITE_SET_UNIT_INCREMENT_20);
        scroll.getAccessibleContext()
                .setAccessibleName("Opciones de navegacion desplazables");
        add(scroll);
        JPanel pie = new JPanel(new GridLayout(0, 1, 0, ESPACIO_LAYOUT_7));
        pie.setOpaque(false);
        JButton cambiar = entrada("Cambiar mi clave", false);
        JButton cerrar = entrada("Cerrar sesion", false);
        cambiar.addActionListener(e -> clave.run());
        cerrar.addActionListener(e -> salir.run());
        pie.add(cambiar);
        pie.add(cerrar);
        add(pie, BorderLayout.SOUTH);
        seleccionar("Inicio");
    }

    /**
     * Ejecuta la operacion de entrada.
     * @param texto Texto
     * @param submenu Submenu
     * @return resultado de la operacion
     */
    private JButton entrada(final String texto, final boolean submenu) {
        JButton b = new JButton(texto);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, DIMENSION_PANEL_37));
        b.setPreferredSize(new Dimension(DIMENSION_PANEL_210,
                DIMENSION_PANEL_36));
        b.setFont(new Font("SansSerif", Font.PLAIN, TAMANO_FUENTE_12));
        b.setMargin(new Insets(ESPACIO_LAYOUT_6, submenu ? ESPACIO_LAYOUT_13
                : ESPACIO_LAYOUT_9, ESPACIO_LAYOUT_6, ESPACIO_LAYOUT_7));
        return b;
    }

    /**
     * Actualiza titulo.
     * @param nombre Nombre utilizado para identificar el registro
     */
    private void actualizarTitulo(final String nombre) {
        boolean abierto = grupos.get(nombre).isVisible();
        String titulo = nombre.equals("Administracion y documentos")
                ? "Administracion y<br>documentos" : nombre;
        cabeceras.get(nombre).setText("<html>" + (abierto ? "&#9662; "
                : "&#9656; ") + titulo + "</html>");
    }

    /**
     *  Ejecuta la operacion de desplegar.
     *  @param nombre Nombre utilizado para identificar el registro
     *  @param abierto Abierto
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void desplegar(final String nombre, final boolean abierto) {
        grupos.forEach((n, p) -> {
            boolean visible = n.equals(nombre) && abierto;
            p.setVisible(visible);
            cabeceras.get(n).setSelected(visible);
            actualizarTitulo(n);
        });
        revalidate();
        repaint();
    }

    /**
     *  Ejecuta la operacion de seleccionar.
     *  @param modulo Modulo
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void seleccionar(final String modulo) {
        entradas.forEach((n, b) -> {
            boolean elegido = n.equals(modulo);
            b.setBackground(elegido ? verde : Color.WHITE);
            b.setForeground(elegido ? Color.WHITE : azul);
        });
        String grupo = grupoDe.get(modulo);
        if (grupo != null) {
            desplegar(grupo, true);
        } else if (modulo.equals("Inicio")) {
            desplegar("", false);
        }
    }

    /**
     *  Ejecuta la operacion de grupo abierto.
     *  @param nombre Nombre utilizado para identificar el registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public boolean grupoAbierto(final String nombre) {
        return grupos.containsKey(nombre) && grupos.get(nombre).isVisible();
    }

    /**
     *  Ejecuta la operacion de modulos visibles.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Set<String> modulosVisibles() {
        return Set.copyOf(entradas.keySet());
    }

    /**
     * Componente de contenido desplazable.
     */
    private static final class ContenidoDesplazable extends JPanel implements
            Scrollable {

        /**
         * Valor de limite max 20.
         */
        private static final int LIMITE_MAX_20 = 20;

        /**
         * Valor de limite get scrollable unit increment 20.
         */
        private static final int LIMITE_GET_SCROLLABLE_UNIT_INCREMENT_20 = 20;

        /**
         *  Obtiene preferred scrollable viewport size.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        /**
         *  Obtiene scrollable unit increment.
         *  @param r R
         *  @param orientacion Orientacion
         *  @param direccion Direccion
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public int getScrollableUnitIncrement(final Rectangle r, final int
                orientacion, final int direccion) {
            return LIMITE_GET_SCROLLABLE_UNIT_INCREMENT_20;
        }

        /**
         *  Obtiene scrollable block increment.
         *  @param r R
         *  @param orientacion Orientacion
         *  @param direccion Direccion
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public int getScrollableBlockIncrement(final Rectangle r, final int
                orientacion, final int direccion) {
            return Math.max(LIMITE_MAX_20, r.height - LIMITE_MAX_20);
        }

        /**
         *  Obtiene scrollable tracks viewport width.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        /**
         *  Obtiene scrollable tracks viewport height.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}

