package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.Mascota;
import com.vetcuida.model.Propietario;
import com.vetcuida.model.Rol;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.PacientesRepository;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.PacientesService;
import com.vetcuida.validation.Validaciones;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Componente de pacientes service impl.
 */
@Service
@RequiredArgsConstructor
public final class PacientesServiceImpl implements PacientesService {

    /**
     * Valor de longitud maxima 2000.
     */
    private static final int LONGITUD_MAXIMA_2000 = 2000;

    /**
     * Valor de longitud maxima 1000.
     */
    private static final int LONGITUD_MAXIMA_1000 = 1000;

    /**
     * Valor de longitud maxima 30.
     */
    private static final int LONGITUD_MAXIMA_30 = 30;

    /**
     * Valor de longitud maxima 80.
     */
    private static final int LONGITUD_MAXIMA_80 = 80;

    /**
     * Valor de longitud maxima 100.
     */
    private static final int LONGITUD_MAXIMA_100 = 100;

    /**
     * Valor de longitud maxima 250.
     */
    private static final int LONGITUD_MAXIMA_250 = 250;

    /**
     * Valor de longitud maxima 254.
     */
    private static final int LONGITUD_MAXIMA_254 = 254;

    /**
     * Valor de longitud maxima 20.
     */
    private static final int LONGITUD_MAXIMA_20 = 20;

    /**
     * Valor de longitud maxima 150.
     */
    private static final int LONGITUD_MAXIMA_150 = 150;

    /**
     * Valor de longitud maxima 8.
     */
    private static final int LONGITUD_MAXIMA_8 = 8;

    /**
     * Puerto de persistencia del modulo.
     */
    private final PacientesRepository repositorio;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Publicador de cambios para actualizar las vistas.
     */
    private final PublicadorEventos eventos;

    /**
     * Ejecuta la operacion de texto.
     * @param s S
     * @param campo Campo
     * @param max Max
     * @param obligatorio Obligatorio
     * @return resultado de la operacion
     */
    private String texto(final String s, final String campo, final int max,
            final boolean obligatorio) {
        return Validaciones.texto(s, campo, max, obligatorio);
    }

    /**
     * Ejecuta la operacion de leer.
     */
    private void leer() {
        sesion.exigir(Rol.values());
    }

    /**
     * Ejecuta la operacion de escribir.
     */
    private void escribir() {
        sesion.exigir(Rol.ADMINISTRADOR, Rol.RECEPCION);
    }

    /**
     *  Ejecuta la operacion de propietarios.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Propietario> propietarios() {
        leer();
        return repositorio.propietarios();
    }

    /**
     *  Ejecuta la operacion de mascotas.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Mascota> mascotas() {
        leer();
        return repositorio.mascotas();
    }

    /**
     *  Ejecuta la operacion de propietario.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Propietario propietario(final long id) {
        leer();
        return repositorio.propietario(id).orElseThrow(() -> new
                ReglaNegocioException("Propietario inexistente."));
    }

    /**
     *  Ejecuta la operacion de mascota.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Mascota mascota(final long id) {
        leer();
        return repositorio.mascota(id).orElseThrow(() -> new
                ReglaNegocioException("Mascota inexistente."));
    }

    /**
     *  Persiste .
     *  @param p P
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardar(final Propietario p) {
        escribir();
        Objects.requireNonNull(p);
        p.setDni(texto(p.getDni(), "DNI", LONGITUD_MAXIMA_8, true));
        if (!p.getDni().matches("[0-9]{8}")) {
            throw new ReglaNegocioException("El DNI debe tener 8 digitos.");
        }
        p.setNombres(texto(p.getNombres(), "Nombres", LONGITUD_MAXIMA_150,
                true));
        p.setTelefono(texto(p.getTelefono(), "Telefono", LONGITUD_MAXIMA_20,
                true));
        if (!p.getTelefono().matches("[+0-9 ()-]{6,20}")) {
            throw new ReglaNegocioException("Telefono invalido.");
        }
        p.setCorreo(texto(p.getCorreo(), "Correo", LONGITUD_MAXIMA_254, false));
        if (!p.getCorreo().isEmpty() && !com.vetcuida.validation.Validaciones
                .correoValido(p.getCorreo())) {
            throw new ReglaNegocioException("Correo invalido. Ejemplo: "
                    + "nombre@dominio.com");
        }
        p.setDireccion(texto(p.getDireccion(), "Domicilio",
                LONGITUD_MAXIMA_250, false));
        p.setDistrito(texto(p.getDistrito(), "Distrito", LONGITUD_MAXIMA_100,
                false));
        if (p.getId() != null) {
            propietario(p.getId());
        }
        if (repositorio.dniOcupado(p.getDni(), p.getId())) {
            throw new ReglaNegocioException("Ya existe otro propietario con "
                    + "ese DNI.");
        }
        long id = repositorio.guardar(p);
        eventos.publicar();
        return id;
    }

    /**
     *  Persiste .
     *  @param m M
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardar(final Mascota m) {
        escribir();
        Objects.requireNonNull(m);
        if (m.getPropietarioId() == null) {
            throw new ReglaNegocioException("Seleccione un propietario.");
        }
        propietario(m.getPropietarioId());
        if (m.getId() != null) {
            mascota(m.getId());
        }
        m.setNombre(texto(m.getNombre(), "Nombre", LONGITUD_MAXIMA_80, true));
        m.setEspecie(texto(m.getEspecie(), "Especie", LONGITUD_MAXIMA_30,
                true));
        if (!Set.of("PERRO", "GATO", "OTRO").contains(m.getEspecie())) {
            throw new ReglaNegocioException("Especie invalida.");
        }
        m.setEspecieDetalle(texto(m.getEspecieDetalle(), "Especie especifica",
                LONGITUD_MAXIMA_80, "OTRO".equals(m.getEspecie())));
        if (!"OTRO".equals(m.getEspecie())) {
            m.setEspecieDetalle("");
        }
        m.setRaza(texto(m.getRaza(), "Raza", LONGITUD_MAXIMA_80, false));
        if (m.getNacimiento() != null && m.getNacimiento().isAfter(LocalDate
                .now())) {
            throw new ReglaNegocioException("La fecha de nacimiento no "
                    + "puede ser futura.");
        }
        if (m.getNacimiento() == null && m.isNacimientoEstimado()) {
            throw new ReglaNegocioException("Indique la fecha aproximada o "
                    + "desmarque nacimiento estimado.");
        }
        if (m.getPeso() != null && (m.getPeso().signum() <= 0 || m.getPeso()
                .compareTo(new BigDecimal("999999.99")) > 0 || m.getPeso()
                .scale() > 2)) {
            throw new ReglaNegocioException("Peso: numero positivo con "
                    + "hasta dos decimales.");
        }
        m.setSexo(texto(m.getSexo(), "Sexo", LONGITUD_MAXIMA_20, false));
        if (m.getSexo().isEmpty()) {
            m.setSexo("NO REGISTRADO");
        }
        if (!Set.of("MACHO", "HEMBRA", "NO REGISTRADO").contains(m.getSexo())) {
            throw new ReglaNegocioException("Sexo invalido.");
        }
        m.setColor(texto(m.getColor(), "Color", LONGITUD_MAXIMA_80, false));
        m.setAlergias(texto(m.getAlergias(), "Alergias", LONGITUD_MAXIMA_1000,
                false));
        m.setObservaciones(texto(m.getObservaciones(), "Observaciones",
                LONGITUD_MAXIMA_2000, false));
        long id = repositorio.guardar(m);
        eventos.publicar();
        return id;
    }
}

