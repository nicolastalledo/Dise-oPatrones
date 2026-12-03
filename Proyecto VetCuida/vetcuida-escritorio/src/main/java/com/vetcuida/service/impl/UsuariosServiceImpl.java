package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.Rol;
import com.vetcuida.model.Usuario;
import com.vetcuida.model.Veterinario;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.UsuariosRepository;
import com.vetcuida.repository.impl.UsuariosRepositoryJdbc;
import com.vetcuida.security.Claves;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.UsuariosService;
import com.vetcuida.validation.Validaciones;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de usuarios service impl.
 */
@Service
public final class UsuariosServiceImpl implements UsuariosService {

    /**
     * Valor de longitud maxima 150.
     */
    private static final int LONGITUD_MAXIMA_150 = 150;

    /**
     * Valor de longitud maxima 80.
     */
    private static final int LONGITUD_MAXIMA_80 = 80;

    /**
     * Puerto de persistencia del modulo.
     */
    private final UsuariosRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public UsuariosServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos, final
            UsuariosRepository valorRepositorio) {
        this.datos = valorDatos;
        this.sesion = valorSesion;
        this.eventos = valorEventos;
        this.repositorio = valorRepositorio;
    }

    /**
     * Constructor compatible para pruebas de integracion existentes.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     */
    public UsuariosServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                UsuariosRepositoryJdbc(valorDatos));
    }

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Publicador de cambios para actualizar las vistas.
     */
    private final PublicadorEventos eventos;

    /**
     * Ejecuta la operacion de admin.
     */
    private void admin() {
        sesion.exigir(Rol.ADMINISTRADOR);
    }

    /**
     * Ejecuta la operacion de nombre.
     * @param s S
     * @param max Max
     * @return resultado de la operacion
     */
    private String nombre(final String s, final int max) {
        return Validaciones.requerido(s, "Campo", max);
    }

    /**
     * Ejecuta la operacion de clave.
     * @param c C
     */
    private void clave(final char[] c) {
        Validaciones.clave(c);
    }

    /**
     *  Ejecuta la operacion de usuarios.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Map<String, Object>> usuarios() {
        admin();
        return repositorio.buscarUsuario1();
    }

    /**
     *  Ejecuta la operacion de crear usuario.
     *  @param nombre Nombre utilizado para identificar el registro
     *  @param nombres Nombres
     *  @param rol Rol
     *  @param clave Clave
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long crearUsuario(final String nombre, final String nombres, final
            Rol rol, final char[] clave) {
        try {
            admin();
            String usuario = nombre(nombre, LONGITUD_MAXIMA_80);
            String persona = nombre(nombres, LONGITUD_MAXIMA_150);
            if (!usuario.matches("[A-Za-z0-9_.-]{3,80}") || rol == null) {
                throw new ReglaNegocioException("Usuario: minimo 3 letras, "
                        + "numeros, puntos o guiones.");
            }
            clave(clave);
            if (!repositorio.buscarUsuario2(usuario).isEmpty()) {
                throw new ReglaNegocioException("El usuario ya existe.");
            }
            String hash = Claves.crear(clave);
            long id = datos.enTransaccion(d -> {
                long nuevo = repositorio.guardarUsuario3(Usuario
                        .paraRegistro1(usuario, hash, Rol.valueOf(rol.name()),
                        true));
                if (rol == Rol.VETERINARIO) {
                    repositorio.guardarVeterinario4(Veterinario
                            .paraRegistro1(((Number) (Object) (nuevo))
                            .longValue(), persona));
                }
                return nuevo;
            });
            eventos.publicar();
            return id;
        } finally {
            if (clave != null) {
                Arrays.fill(clave, '\0');
            }
        }
    }

    /**
     *  Ejecuta la operacion de activar.
     *  @param id Identificador persistente del registro
     *  @param activo Activo
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void activar(final long id, final boolean activo) {
        admin();
        datos.enTransaccion(d -> {
            var f = repositorio.buscarUsuario5(id);
            if (f.isEmpty()) {
                throw new ReglaNegocioException("Usuario inexistente.");
            }
            if (!activo && f.get(0).get("nombre").equals(sesion.usuario())) {
                throw new
                        ReglaNegocioException("No puede desactivar su propia "
                        + "sesion.");
            }
            repositorio.actualizarUsuario6(activo, id);
            return null;
        });
        eventos.publicar();
    }

    /**
     *  Ejecuta la operacion de cambiar clave.
     *  @param actual Actual
     *  @param nueva Nueva
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void cambiarClave(final char[] actual, final char[] nueva) {
        try {
            sesion.exigirAutenticado();
            clave(nueva);
            var f = repositorio.buscarUsuario7(sesion.usuario());
            if (f.isEmpty() || !Claves.coincide(actual, f.get(0)
                    .get("clave_hash").toString())) {
                throw new
                        ReglaNegocioException(
                                "La clave actual no es correcta.");
            }
            if (Claves.coincide(nueva, f.get(0).get("clave_hash").toString())) {
                throw new ReglaNegocioException("La nueva clave debe ser "
                        + "diferente de la actual.");
            }
            repositorio.actualizarUsuario8(Claves.crear(nueva), f.get(0)
                    .get("id"));
            sesion.requerirCambioClave(false);
        } finally {
            if (actual != null) {
                Arrays.fill(actual, '\0');
            }
            if (nueva != null) {
                Arrays.fill(nueva, '\0');
            }
        }
    }
}

