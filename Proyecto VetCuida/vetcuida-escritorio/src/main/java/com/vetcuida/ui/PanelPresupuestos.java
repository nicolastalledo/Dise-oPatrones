package com.vetcuida.ui;

import com.vetcuida.dto.Cotizacion;
import com.vetcuida.pattern.singleton.ConfiguracionVetCuida;
import com.vetcuida.ui.component.Formulario;
import com.vetcuida.ui.component.VistasAdaptables;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Vista del cotizador. Captura selecciones; el servicio conserva todas las
 * reglas.
 */
public final class PanelPresupuestos extends JPanel {

    /**
     * Valor de dimension panel 60.
     */
    private static final int DIMENSION_PANEL_60 = 60;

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
     * Valor de dimension texto 20.
     */
    private static final int DIMENSION_TEXTO_20 = 20;

    /**
     * Valor de dimension texto 5.
     */
    private static final int DIMENSION_TEXTO_5 = 5;

    /**
     * Datos inmutables de seleccion.
     * @param mascota Mascota
     * @param analisis Analisis
     * @param curacion Curacion
     */
    public record Seleccion(long mascota, boolean analisis, boolean curacion) {
    }

    /**
     * Mascota.
     */
    private final JComboBox<Formulario.Opcion> mascota = new JComboBox<>();

    /**
     * Analisis.
     */
    private final JCheckBox analisis = new JCheckBox("Agregar analisis S/ "
            + ConfiguracionVetCuida.getInstance().precioAnalisis());

    /**
     * Curacion.
     */
    private final JCheckBox curacion = new JCheckBox("Agregar curacion S/ "
            + ConfiguracionVetCuida.getInstance().precioCuracion());

    /**
     * Resultado.
     */
    private final JTextArea resultado = new JTextArea(DIMENSION_TEXTO_5,
            DIMENSION_TEXTO_20);

    /**
     * Calcular.
     */
    private final JButton calcular = new JButton("Calcular");

    /**
     * Guardar.
     */
    private final JButton guardar = new JButton("Guardar presupuesto");

    /**
     * Inicializa las dependencias y el estado del componente.
     */
    public PanelPresupuestos() {
        super(new BorderLayout(ESPACIO_LAYOUT_10, ESPACIO_LAYOUT_12));
        setOpaque(false);
        JTextArea ayuda = new JTextArea("Seleccione la mascota para "
                + "aplicar la " + "membresia vigente de su " + "propietario.");
        ayuda.setEditable(false);
        ayuda.setOpaque(false);
        ayuda.setLineWrap(true);
        ayuda.setWrapStyleWord(true);
        JPanel campos = new JPanel(new GridLayout(0, 1, 0, ESPACIO_LAYOUT_8));
        campos.setOpaque(false);
        campos.add(ayuda);
        campos.add(new JLabel("Mascota"));
        mascota.setPrototypeDisplayValue(new Formulario.Opcion(0,
                "Paciente - Propietario"));
        campos.add(mascota);
        campos.add(new JLabel("Consulta general S/ " + ConfiguracionVetCuida
                .getInstance().precioConsulta()));
        campos.add(analisis);
        campos.add(curacion);
        add(VistasAdaptables.desplazar(campos), BorderLayout.NORTH);
        resultado.setEditable(false);
        resultado.setLineWrap(true);
        resultado.setWrapStyleWord(true);
        resultado.setText("Seleccione una mascota y pulse "
                + "Calcular.\nEl presupuesto " + "incluye la "
                + "consulta general y los " + "adicionales que " + "marque.");
        JScrollPane resumen = new JScrollPane(resultado);
        resumen.setMinimumSize(new Dimension(0, DIMENSION_PANEL_60));
        resumen.setBorder(BorderFactory
                .createTitledBorder("Resultado de la cotizacion"));
        add(resumen, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new GridLayout(1, 2, ESPACIO_LAYOUT_8, 0));
        acciones.setOpaque(false);
        acciones.add(calcular);
        acciones.add(guardar);
        add(acciones, BorderLayout.SOUTH);
        calcular.setEnabled(false);
        guardar.setEnabled(false);
        analisis.addActionListener(e -> invalidar());
        curacion.addActionListener(e -> invalidar());
        mascota.addActionListener(e -> invalidar());
    }

    /**
     *  Ejecuta la operacion de acciones.
     *  @param cotizar Cotizar
     *  @param persistir Persistir
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void acciones(final Consumer<Seleccion> cotizar, final
            Consumer<Seleccion> persistir) {
        calcular.addActionListener(e -> ejecutar(cotizar));
        guardar.addActionListener(e -> ejecutar(persistir));
    }

    /**
     * Ejecuta la operacion de ejecutar.
     * @param accion Accion
     */
    private void ejecutar(final Consumer<Seleccion> accion) {
        try {
            accion.accept(new Seleccion(Formulario.id(mascota), analisis
                    .isSelected(), curacion.isSelected()));
        } catch (IllegalArgumentException e) {
            Formulario.error(this, e);
        }
    }

    /**
     *  Ejecuta la operacion de cargar mascotas.
     *  @param filas Filas
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void cargarMascotas(final List<Map<String, Object>> filas) {
        mascota.removeAllItems();
        for (var fila : filas) {
            mascota.addItem(new Formulario.Opcion(((Number) fila.get("id"))
                    .longValue(), fila.get("nombre") + " - " + fila
                    .get("propietario")));
        }
        calcular.setEnabled(mascota.getItemCount() > 0);
        guardar.setEnabled(mascota.getItemCount() > 0);
        if (filas.isEmpty()) {
            resultado.setText("Registre primero un "
                    + "propietario y su mascota en " + "Pacientes.");
        }
    }

    /**
     * Ejecuta la operacion de invalidar.
     */
    private void invalidar() {
        resultado.setText("Seleccion actualizada. Pulse " + "Calcular "
                + "para ver el importe vigente.");
    }

    /**
     *  Ejecuta la operacion de mostrar cotizacion.
     *  @param cotizacion Cotizacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void mostrarCotizacion(final Cotizacion cotizacion) {
        resultado.setText(cotizacion.descripcion() + "\nSubtotal: S/ "
                + cotizacion.subtotal() + "\nDescuento: " + cotizacion
                .descuento() + "%\nTotal: S/ " + cotizacion.total());
        resultado.setCaretPosition(0);
    }

    /**
     *  Ejecuta la operacion de guardando.
     *  @param ocupado Ocupado
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void guardando(final boolean ocupado) {
        guardar.setEnabled(!ocupado && mascota.getItemCount() > 0);
        calcular.setEnabled(!ocupado && mascota.getItemCount() > 0);
        mascota.setEnabled(!ocupado);
        analisis.setEnabled(!ocupado);
        curacion.setEnabled(!ocupado);
    }
}

