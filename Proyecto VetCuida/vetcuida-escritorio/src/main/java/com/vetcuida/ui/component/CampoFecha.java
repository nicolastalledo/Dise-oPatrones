package com.vetcuida.ui.component;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.function.IntConsumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 * Campo editable con calendario Swing reutilizable, sin nuevas dependencias.
 */
public final class CampoFecha extends JPanel {

    /**
     * Valor de limite mover 9999.
     */
    private static final int LIMITE_MOVER_9999 = 9999;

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
     * Valor de limite pintar 42.
     */
    private static final int LIMITE_PINTAR_42 = 42;

    /**
     * Valor de limite spinnernumbermodel 59.
     */
    private static final int LIMITE_SPINNERNUMBERMODEL_59 = 59;

    /**
     * Valor de limite spinnernumbermodel 23.
     */
    private static final int LIMITE_SPINNERNUMBERMODEL_23 = 23;

    /**
     * Valor de espacio layout 4.
     */
    private static final int ESPACIO_LAYOUT_4 = 4;

    /**
     * Valor de espacio layout 7.
     */
    private static final int ESPACIO_LAYOUT_7 = 7;

    /**
     * Valor de espacio layout 6.
     */
    private static final int ESPACIO_LAYOUT_6 = 6;

    /**
     * Valor de limite spinnernumbermodel 9999.
     */
    private static final int LIMITE_SPINNERNUMBERMODEL_9999 = 9999;

    /**
     * Valor de margen 14.
     */
    private static final int MARGEN_14 = 14;

    /**
     * Valor de espacio layout 10.
     */
    private static final int ESPACIO_LAYOUT_10 = 10;

    /**
     * Valor de espacio layout 8.
     */
    private static final int ESPACIO_LAYOUT_8 = 8;

    /**
     * Valor de limite of 9.
     */
    private static final int LIMITE_OF_9 = 9;

    /**
     * Valor de columnas campo 12.
     */
    private static final int COLUMNAS_CAMPO_12 = 12;

    /**
     * Valor de columnas campo 19.
     */
    private static final int COLUMNAS_CAMPO_19 = 19;

    /**
     * Valor de espacio layout 5.
     */
    private static final int ESPACIO_LAYOUT_5 = 5;

    /**
     * Fecha.
     */
    public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter
            .ISO_LOCAL_DATE;

    /**
     * Fecha hora.
     */
    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle
            .STRICT);

    /**
     * Texto.
     */
    private final JTextField texto;

    /**
     * Con hora.
     */
    private final boolean conHora;

    /**
     * Calendario.
     */
    private final JButton calendario = new JButton(new IconoCalendario());

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valor Valor
     * @param valorConHora Valor con hora
     */
    public CampoFecha(final String valor, final boolean valorConHora) {
        super(new BorderLayout(ESPACIO_LAYOUT_5, 0));
        this.conHora = valorConHora;
        texto = new JTextField(valor == null ? "" : valor, valorConHora
                ? COLUMNAS_CAMPO_19 : COLUMNAS_CAMPO_12);
        texto.setToolTipText(valorConHora ? "Escriba AAAA-MM-DD HH:mm o "
                + "elija en el " + "calendario"
                : "Escriba AAAA-MM-DD o elija en " + "el calendario");
        calendario.setToolTipText("Abrir calendario (Alt + Flecha " + "abajo)");
        calendario.getAccessibleContext().setAccessibleName("Abrir calendario");
        add(texto);
        add(calendario, BorderLayout.EAST);
        calendario.addActionListener(e -> abrir());
        texto.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN,
                InputEvent.ALT_DOWN_MASK), "calendario");
        texto.getActionMap().put("calendario", new AbstractAction() {

            /**
             *  Ejecuta la operacion de action performed.
             *  @param e E
             * @implSpec Las subclases conservan el contrato del caso de uso.
             */
            public void actionPerformed(final ActionEvent e) {
                abrir();
            }
        });
    }

    /**
     *  Ejecuta la operacion de campo.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public JTextField campo() {
        return texto;
    }

    /**
     * Ejecuta la operacion de agregar.
     * @param panel Panel
     * @param etiqueta Etiqueta
     * @param valor Valor
     * @param hora Hora
     * @return resultado de la operacion
     */
    public static JTextField agregar(final JPanel panel, final String
            etiqueta, final Object valor, final boolean hora) {
        CampoFecha c = new CampoFecha(valor == null ? "" : valor.toString(),
                hora);
        panel.add(new JLabel(etiqueta));
        panel.add(c);
        return c.campo();
    }

    /**
     *  Ejecuta la operacion de fecha.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public LocalDate fecha() {
        String s = texto.getText().strip();
        if (s.isEmpty()) {
            return null;
        }
        return conHora ? LocalDateTime.parse(s, FECHA_HORA).toLocalDate()
                : LocalDate.parse(s, FORMATO_FECHA);
    }

    /**
     *  Ejecuta la operacion de seleccionar.
     *  @param fecha Fecha
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void seleccionar(final LocalDate fecha) {
        if (fecha == null) {
            texto.setText("");
            return;
        }
        LocalTime hora = LocalTime.of(LIMITE_OF_9, 0);
        if (conHora) {
            try {
                hora = LocalDateTime.parse(texto.getText().strip(),
                        FECHA_HORA).toLocalTime();
            } catch (DateTimeException ignored) {
            }
        }
        texto.setText(conHora ? LocalDateTime.of(fecha, hora)
                .format(FECHA_HORA) : fecha.format(FORMATO_FECHA));
    }

    /**
     * Ejecuta la operacion de abrir.
     */
    private void abrir() {
        Window padre = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(padre, "Seleccionar fecha", Dialog
                .ModalityType.APPLICATION_MODAL);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialogo.setContentPane(crearVistaCalendario(dialogo::dispose));
        dialogo.getRootPane().registerKeyboardAction(e -> dialogo.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent
                .WHEN_IN_FOCUSED_WINDOW);
        dialogo.pack();
        dialogo.setResizable(false);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    /**
     *  Vista reutilizable; permite probar el calendario sin abrir
     *  ventanas nativas.
     *  @param cerrar Cerrar
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public JPanel crearVistaCalendario(final Runnable cerrar) {
        LocalDate seleccion;
        try {
            seleccion = fecha();
        } catch (DateTimeException e) {
            seleccion = null;
        }
        if (seleccion == null) {
            seleccion = LocalDate.now();
        }
        final LocalDate original = seleccion;
        JPanel raiz = new JPanel(new BorderLayout(ESPACIO_LAYOUT_8,
                ESPACIO_LAYOUT_10));
        raiz.setBorder(BorderFactory.createEmptyBorder(MARGEN_14, MARGEN_14,
                MARGEN_14, MARGEN_14));
        String[] meses = {"Enero", "Febrero", "Marzo", "Abril", "Mayo",
                "Junio", "Julio", "Agosto", "Septiembre", "Octubre",
                "Noviembre", "Diciembre" };
        JComboBox<String> mes = new JComboBox<>(meses);
        mes.setSelectedIndex(seleccion.getMonthValue() - 1);
        JSpinner ano = new JSpinner(new SpinnerNumberModel(seleccion
                .getYear(), 1, LIMITE_SPINNERNUMBERMODEL_9999, 1));
        ano.setEditor(new JSpinner.NumberEditor(ano, "#"));
        mes.getAccessibleContext().setAccessibleName("Mes");
        ano.getAccessibleContext().setAccessibleName("Ano");
        JButton anterior = new JButton("<");
        JButton siguiente = new JButton(">");
        anterior.setToolTipText("Mes anterior");
        siguiente.setToolTipText("Mes siguiente");
        JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.CENTER,
                ESPACIO_LAYOUT_6, 0));
        cabecera.add(anterior);
        cabecera.add(mes);
        cabecera.add(ano);
        cabecera.add(siguiente);
        raiz.add(cabecera, BorderLayout.NORTH);
        JPanel dias = new JPanel(new GridLayout(ESPACIO_LAYOUT_7,
                ESPACIO_LAYOUT_7, ESPACIO_LAYOUT_4, ESPACIO_LAYOUT_4));
        JSpinner horas = new JSpinner(new SpinnerNumberModel(originalHora()
                .getHour(), 0, LIMITE_SPINNERNUMBERMODEL_23, 1));
        JSpinner minutos = new JSpinner(new SpinnerNumberModel(originalHora()
                .getMinute(), 0, LIMITE_SPINNERNUMBERMODEL_59, 1));
        horas.getAccessibleContext().setAccessibleName("Hora");
        minutos.getAccessibleContext().setAccessibleName("Minutos");
        Runnable pintar = () -> {
            dias.removeAll();
            for (String dia : new String[] {"Lu", "Ma", "Mi", "Ju", "Vi",
                    "Sa", "Do" }) {
                dias.add(new JLabel(dia, SwingConstants.CENTER));
            }
            YearMonth ym = YearMonth.of(((Number) ano.getValue()).intValue(),
                    mes.getSelectedIndex() + 1);
            int inicio = ym.atDay(1).getDayOfWeek().getValue() - 1;
            for (int celda = 0; celda < LIMITE_PINTAR_42; celda++) {
                int dia = celda - inicio + 1;
                if (dia < 1 || dia > ym.lengthOfMonth()) {
                    dias.add(new JLabel(""));
                    continue;
                }
                LocalDate fecha = ym.atDay(dia);
                JButton boton = new JButton(Integer.toString(dia));
                boton.setMargin(new Insets(ESPACIO_LAYOUT_7, ESPACIO_LAYOUT_7,
                        ESPACIO_LAYOUT_7, ESPACIO_LAYOUT_7));
                boton.getAccessibleContext().setAccessibleName(fecha
                        .toString());
                if (fecha.equals(original)) {
                    boton.setBorder(BorderFactory.createLineBorder(new
                            Color(COMPONENTE_RGB_24, COMPONENTE_RGB_128,
                            COMPONENTE_RGB_112), 2));
                }
                boton.addActionListener(e -> {
                    seleccionar(fecha);
                    if (conHora) {
                        texto.setText(LocalDateTime.of(fecha, LocalTime
                                .of((int) horas.getValue(), (int) minutos
                                .getValue())).format(FECHA_HORA));
                    }
                    cerrar.run();
                    texto.requestFocusInWindow();
                });
                dias.add(boton);
            }
            dias.revalidate();
            dias.repaint();
        };
        mes.addActionListener(e -> pintar.run());
        ano.addChangeListener(e -> pintar.run());
        IntConsumer mover = delta -> {
            YearMonth ym = YearMonth.of((int) ano.getValue(), mes
                    .getSelectedIndex() + 1).plusMonths(delta);
            if (ym.getYear() >= 1 && ym.getYear() <= LIMITE_MOVER_9999) {
                ano.setValue(ym.getYear());
                mes.setSelectedIndex(ym.getMonthValue() - 1);
            }
        };
        anterior.addActionListener(e -> mover.accept(-1));
        siguiente.addActionListener(e -> mover.accept(1));
        JPanel pie = new JPanel(new GridLayout(0, 1, ESPACIO_LAYOUT_5,
                ESPACIO_LAYOUT_5));
        if (conHora) {
            JPanel horario = new JPanel(new FlowLayout());
            horario.add(new JLabel("Hora"));
            horario.add(horas);
            horario.add(new JLabel(":"));
            horario.add(minutos);
            pie.add(horario);
        }
        JPanel botones = new JPanel(new FlowLayout());
        JButton hoy = new JButton("Hoy");
        JButton limpiar = new JButton("Limpiar");
        JButton cancelar = new JButton("Cancelar");
        botones.add(hoy);
        botones.add(limpiar);
        botones.add(cancelar);
        pie.add(botones);
        hoy.addActionListener(e -> {
            LocalDate fecha = LocalDate.now();
            ano.setValue(fecha.getYear());
            mes.setSelectedIndex(fecha.getMonthValue() - 1);
        });
        limpiar.addActionListener(e -> {
            texto.setText("");
            cerrar.run();
        });
        cancelar.addActionListener(e -> cerrar.run());
        raiz.add(dias);
        raiz.add(pie, BorderLayout.SOUTH);
        pintar.run();
        return raiz;
    }

    /**
     * Ejecuta la operacion de original hora.
     * @return resultado de la operacion
     */
    private LocalTime originalHora() {
        try {
            return LocalDateTime.parse(texto.getText().strip(), FECHA_HORA)
                    .toLocalTime();
        } catch (DateTimeException e) {
            return LocalTime.of(LIMITE_OF_9, 0);
        }
    }

    /**
     * Componente de icono calendario.
     */
    private static final class IconoCalendario implements Icon {

        /**
         * Valor de limite fill rect 10.
         */
        private static final int LIMITE_FILL_RECT_10 = 10;

        /**
         * Valor de limite fill rect 5.
         */
        private static final int LIMITE_FILL_RECT_5 = 5;

        /**
         * Valor de limite paint icon 3.
         */
        private static final int LIMITE_PAINT_ICON_3 = 3;

        /**
         * Valor de limite draw line 13.
         */
        private static final int LIMITE_DRAW_LINE_13 = 13;

        /**
         * Valor de limite draw line 5.
         */
        private static final int LIMITE_DRAW_LINE_5 = 5;

        /**
         * Valor de limite draw line 6.
         */
        private static final int LIMITE_DRAW_LINE_6 = 6;

        /**
         * Valor de limite fill rect 15.
         */
        private static final int LIMITE_FILL_RECT_15 = 15;

        /**
         * Valor de limite fill rect 4.
         */
        private static final int LIMITE_FILL_RECT_4 = 4;

        /**
         * Valor de limite draw rect 13.
         */
        private static final int LIMITE_DRAW_RECT_13 = 13;

        /**
         * Valor de limite draw rect 15.
         */
        private static final int LIMITE_DRAW_RECT_15 = 15;

        /**
         * Valor de limite draw rect 4.
         */
        private static final int LIMITE_DRAW_RECT_4 = 4;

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
         * Valor de limite get icon height 20.
         */
        private static final int LIMITE_GET_ICON_HEIGHT_20 = 20;

        /**
         * Valor de limite get icon width 20.
         */
        private static final int LIMITE_GET_ICON_WIDTH_20 = 20;

        /**
         *  Obtiene icon width.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public int getIconWidth() {
            return LIMITE_GET_ICON_WIDTH_20;
        }

        /**
         *  Obtiene icon height.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public int getIconHeight() {
            return LIMITE_GET_ICON_HEIGHT_20;
        }

        /**
         *  Ejecuta la operacion de paint icon.
         *  @param c C
         *  @param g G
         *  @param x X
         *  @param y Y
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public void paintIcon(final Component c, final Graphics g, final int
                x, final int y) {
            g.setColor(new Color(COMPONENTE_RGB_24, COMPONENTE_RGB_63,
                    COMPONENTE_RGB_76));
            g.drawRect(x + 2, y + LIMITE_DRAW_RECT_4, LIMITE_DRAW_RECT_15,
                    LIMITE_DRAW_RECT_13);
            g.fillRect(x + 2, y + LIMITE_FILL_RECT_4, LIMITE_FILL_RECT_15,
                    LIMITE_FILL_RECT_4);
            g.drawLine(x + LIMITE_DRAW_LINE_6, y + 1, x + LIMITE_DRAW_LINE_6,
                    y + LIMITE_DRAW_LINE_5);
            g.drawLine(x + LIMITE_DRAW_LINE_13, y + 1, x
                    + LIMITE_DRAW_LINE_13, y + LIMITE_DRAW_LINE_5);
            for (int r = 0; r < 2; r++) {
                for (int col = 0; col < LIMITE_PAINT_ICON_3; col++) {
                    g.fillRect(x + LIMITE_FILL_RECT_5 + col
                            * LIMITE_FILL_RECT_4, y + LIMITE_FILL_RECT_10 + r
                            * LIMITE_FILL_RECT_4, 2, 2);
                }
            }
        }
    }
}

