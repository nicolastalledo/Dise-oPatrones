package com.vetcuida.ui.component;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;

/**
 * Contenido que sigue el ancho disponible y conserva acceso vertical
 * mediante scroll.
 */
public final class VistasAdaptables {

    /**
     * Valor de limite set unit increment 18.
     */
    private static final int LIMITE_SET_UNIT_INCREMENT_18 = 18;

    /**
     * Inicializa las dependencias y el estado del componente.
     */
    private VistasAdaptables() {
    }

    /**
     * Ejecuta la operacion de desplazar.
     * @param contenido Contenedor del modulo seleccionado
     * @return resultado de la operacion
     */
    public static JScrollPane desplazar(final Component contenido) {
        JPanel lienzo = new Lienzo();
        lienzo.add(contenido, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(lienzo, JScrollPane
                .VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane
                .HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setMinimumSize(new Dimension(0, 0));
        scroll.getVerticalScrollBar()
                .setUnitIncrement(LIMITE_SET_UNIT_INCREMENT_18);
        return scroll;
    }

    /**
     * Componente de lienzo.
     */
    private static final class Lienzo extends JPanel implements Scrollable {

        /**
         * Valor de limite max 18.
         */
        private static final int LIMITE_MAX_18 = 18;

        /**
         * Valor de limite get scrollable unit increment 18.
         */
        private static final int LIMITE_GET_SCROLLABLE_UNIT_INCREMENT_18 = 18;

        /**
         * Inicializa las dependencias y el estado del componente.
         */
        Lienzo() {
            super(new BorderLayout());
            setOpaque(false);
        }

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
         *  @param eje Eje
         *  @param direccion Direccion
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public int getScrollableUnitIncrement(final Rectangle r, final int
                eje, final int direccion) {
            return LIMITE_GET_SCROLLABLE_UNIT_INCREMENT_18;
        }

        /**
         *  Obtiene scrollable block increment.
         *  @param r R
         *  @param eje Eje
         *  @param direccion Direccion
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public int getScrollableBlockIncrement(final Rectangle r, final int
                eje, final int direccion) {
            return Math.max(LIMITE_MAX_18, r.height - LIMITE_MAX_18);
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

