package com.vetcuida.config;

import com.vetcuida.pattern.singleton.ConfiguracionVetCuida;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.security.Claves;
import jakarta.annotation.PostConstruct;
import java.awt.GraphicsEnvironment;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Componente de inicializador.
 */
@Component
public final class Inicializador {

    /**
     * Valor de columnas campo 24.
     */
    private static final int COLUMNAS_CAMPO_24 = 24;

    /**
     * Valor de limite insertar 10.
     */
    private static final int LIMITE_INSERTAR_10 = 10;

    /**
     * Valor de limite insertar 5.
     */
    private static final int LIMITE_INSERTAR_5 = 5;

    /**
     * Valor de limite iniciar 128.
     */
    private static final int LIMITE_INICIAR_128 = 128;

    /**
     * Valor de limite iniciar 8.
     */
    private static final int LIMITE_INICIAR_8 = 8;

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     * Demostracion.
     */
    private final boolean demostracion;

    /**
     * Clave inicial.
     */
    private final String claveInicial;

    /**
     * Explicit demonstration fixture for existing integration tests.
     * @param valorDatos Valor datos
     */
    public Inicializador(final DatosRepository valorDatos) {
        this(valorDatos, true, "");
    }

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorDemostracion Valor demostracion
     * @param valorClaveInicial Valor clave inicial
     */
    @Autowired
    public Inicializador(final DatosRepository valorDatos,
            @Value("${vetcuida.demo:false}") final boolean valorDemostracion,
            @Value("${vetcuida.admin.clave-inicial:}") final String
            valorClaveInicial) {
        this.datos = valorDatos;
        this.demostracion = valorDemostracion;
        this.claveInicial = valorClaveInicial;
    }

    /**
     *  Ejecuta la operacion de iniciar.
     *  @throws Exception si no puede completarse la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    @PostConstruct
    public void iniciar() throws Exception {
        String sql;
        try (var in = getClass().getResourceAsStream("/schema.sql")) {
            sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        for (String sentencia : sql.split(";")) {
            if (!sentencia.isBlank()) {
                datos.ejecutar(sentencia);
            }
        }
        Migraciones.aplicar(datos);
        String[] servicios = {"Consulta general", "Analisis de laboratorio",
                "Curacion" };
        BigDecimal[] precios = {ConfiguracionVetCuida.getInstance()
                .precioConsulta(), ConfiguracionVetCuida.getInstance()
                .precioAnalisis(), ConfiguracionVetCuida.getInstance()
                .precioCuracion() };
        for (int i = 0; i < servicios.length; i++) {
            if (datos.consultar("SELECT id FROM "
                    + "servicio_veterinario WHERE " + "nombre=?", servicios[i])
                    .isEmpty()) {
                datos.insertar("INSERT INTO "
                        + "servicio_veterinario(nombre,pr"
                        + "ecio,activo) VALUES(?,?,TRUE)", servicios[i],
                        precios[i]);
            }
        }
        if (datos.consultar("SELECT id FROM usuario").isEmpty()) {
            char[] secreto = demostracion ? "VetCuida2026!".toCharArray()
                    : claveAdministrativa();
            try {
                if (secreto.length < LIMITE_INICIAR_8 || secreto.length
                        > LIMITE_INICIAR_128) {
                    throw new
                            IllegalStateException(
                                    "La clave inicial debe tener de "
                                    + "8 a 128 caracteres.");
                }
                cuenta("admin", "ADMINISTRADOR", secreto);
                if (demostracion) {
                    cuenta("recepcion", "RECEPCION", secreto);
                    cuenta("veterinario", "VETERINARIO", secreto);
                }
            } finally {
                Arrays.fill(secreto, '\0');
            }
        }
        if (demostracion && datos.consultar("SELECT id FROM veterinario")
                .isEmpty()) {
            datos.ejecutar("INSERT INTO " + "veterinario(usuario_id,nombres"
                    + ",colegiatura) SELECT id,?,? "
                    + "FROM usuario WHERE nombre=?",
                    "Veterinario de demostracion", "DEMO-001", "veterinario");
        }
        if (datos.consultar("SELECT id FROM plan_membresia").isEmpty()) {
            datos.insertar("INSERT INTO " + "plan_membresia(nombre,descuent"
                    + "o,priorida" + "d) VALUES(?,?,?)", "Basico", 0, 0);
            datos.insertar("INSERT INTO " + "plan_membresia(nombre,descuent"
                    + "o,priorida" + "d) VALUES(?,?,?)", "Preferente",
                    LIMITE_INSERTAR_5, 1);
            datos.insertar("INSERT INTO " + "plan_membresia(nombre,descuent"
                    + "o,priorida" + "d) VALUES(?,?,?)", "VIP",
                    LIMITE_INSERTAR_10, 2);
        }
        if (datos.consultar("SELECT id FROM vacuna").isEmpty()) {
            datos.insertar("INSERT INTO " + "vacuna(nombre,especie) "
                    + "VALUES(?,?)", "Antirrabica", "PERRO");
        }
    }

    /**
     * Ejecuta la operacion de cuenta.
     * @param nombre Nombre utilizado para identificar el registro
     * @param rol Rol
     * @param secreto Secreto
     */
    private void cuenta(final String nombre, final String rol, final char[]
            secreto) {
        datos.insertar("INSERT INTO " + "usuario(nombre,clave_hash,rol,"
                + "cambio_cla" + "ve) VALUES(?,?,?,?)", nombre, Claves
                .crear(secreto), rol, !demostracion);
    }

    /**
     * Ejecuta la operacion de clave administrativa.
     * @return resultado de la operacion
     * @throws Exception si no puede completarse la operacion
     */
    private char[] claveAdministrativa() throws Exception {
        if (!claveInicial.isBlank()) {
            return claveInicial.toCharArray();
        }
        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException("Configure "
                    + "VETCUIDA_ADMIN_CLAVE_INICIAL "
                    + "para crear el administrador o "
                    + "active VETCUIDA_DEMO para una " + "demostracion.");
        }
        AtomicReference<char[]> resultado = new AtomicReference<>();
        Runnable solicitar = () -> {
            JPasswordField campo = new JPasswordField(COLUMNAS_CAMPO_24);
            int opcion = JOptionPane.showConfirmDialog(null, campo,
                    "Primera ejecucion: clave " + "temporal de "
                    + "admin (8 a 128 caracteres)", JOptionPane
                            .OK_CANCEL_OPTION);
            if (opcion == JOptionPane.OK_OPTION) {
                resultado.set(campo.getPassword());
            }
            campo.setText("");
        };
        if (SwingUtilities.isEventDispatchThread()) {
            solicitar.run();
        } else {
            SwingUtilities.invokeAndWait(solicitar);
        }
        if (resultado.get() == null) {
            throw new IllegalStateException("Se cancelo la creacion del "
                    + "administrador.");
        }
        return resultado.get();
    }
}

