package com.vetcuida.ui.component;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Window;

/**
 * Componente de ventanas.
 */
public final class Ventanas {

    /**
     * Valor de limite max 250.
     */
    private static final int LIMITE_MAX_250 = 250;

    /**
     * Valor de limite max 24.
     */
    private static final int LIMITE_MAX_24 = 24;

    /**
     * Valor de limite max 300.
     */
    private static final int LIMITE_MAX_300 = 300;

    /**
     * Inicializa las dependencias y el estado del componente.
     */
    private Ventanas() {
    }

    /**
     * Ejecuta la operacion de ajustar.
     * @param ventana Ventana propietaria de los dialogos
     * @param ancho Ancho
     * @param alto Alto
     */
    public static void ajustar(final Window ventana, final int ancho, final
            int alto) {
        Rectangle zona = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getMaximumWindowBounds();
        ventana.setSize(Math.min(ancho, Math.max(LIMITE_MAX_300, zona.width
                - LIMITE_MAX_24)), Math.min(alto, Math.max(LIMITE_MAX_250, zona
                .height - LIMITE_MAX_24)));
    }
}

