package com.vetcuida;

import com.vetcuida.service.ConsultaDatos;
import com.vetcuida.ui.VentanaPrincipal;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * Componente de vet cuida application.
 */
@SpringBootApplication
public class VetCuidaApplication {

    /**
     * Registro tecnico del arranque, separado de los mensajes de la interfaz.
     */
    private static final Logger LOG =
            LoggerFactory.getLogger(VetCuidaApplication.class);

    /**
     * Ejecuta la operacion de main.
     * @param args Args
     */
    public static void main(final String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.Nimbus"
                    + "LookAndFeel");
            var context = new SpringApplicationBuilderBridge().start(args);
            Runtime.getRuntime().addShutdownHook(new Thread(context::close));
            if (Arrays.asList(args).contains("--verificar")) {
                context.getBean(ConsultaDatos.class).resumen();
                System.out.println("VERIFICACION_OK: esquema y "
                        + "servicios " + "disponibles");
                context.close();
                return;
            }
            SwingUtilities.invokeLater(() -> context.getBean(VentanaPrincipal
                    .class).mostrarLogin());
        } catch (Exception e) {
            LOG.error("No se pudo iniciar VetCuida.", e);
            if (!GraphicsEnvironment.isHeadless()) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo iniciar VetCuida. "
                        + "Revise la conexion H2 y el "
                        + "registro de errores.", "Inicio", JOptionPane
                        .ERROR_MESSAGE);
            }
            System.exit(1);
        }
    }

    /**
     * Componente de spring application builder bridge.
     */
    private static final class SpringApplicationBuilderBridge {

        /**
         *  Ejecuta la operacion de start.
         *  @param args Args
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        ConfigurableApplicationContext start(final String[] args) {
            return new SpringApplicationBuilder(VetCuidaApplication.class)
                    .headless(false).web(WebApplicationType.NONE).run(args);
        }
    }

    /**
     * Permite a Spring crear la configuracion de arranque.
     */
    protected VetCuidaApplication() {
    }
}

