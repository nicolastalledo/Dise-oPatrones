package com.vetcuida.repository.impl;

import com.vetcuida.model.Mascota;
import com.vetcuida.model.Propietario;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.PacientesRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de pacientes repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class PacientesRepositoryJdbc implements PacientesRepository {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     * Ejecuta la operacion de texto.
     * @param f F
     * @param k K
     * @return resultado de la operacion
     */
    private String texto(final Map<String, Object> f, final String k) {
        return Objects.toString(f.get(k), "");
    }

    /**
     * Ejecuta la operacion de propietario.
     * @param f F
     * @return resultado de la operacion
     */
    private Propietario propietario(final Map<String, Object> f) {
        var p = new Propietario();
        p.setId(((Number) f.get("id")).longValue());
        p.setDni(texto(f, "dni"));
        p.setNombres(texto(f, "nombres"));
        p.setTelefono(texto(f, "telefono"));
        p.setCorreo(texto(f, "correo"));
        p.setDireccion(texto(f, "direccion"));
        p.setDistrito(texto(f, "distrito"));
        return p;
    }

    /**
     * Ejecuta la operacion de mascota.
     * @param f F
     * @return resultado de la operacion
     */
    private Mascota mascota(final Map<String, Object> f) {
        var m = new Mascota();
        m.setId(((Number) f.get("id")).longValue());
        m.setPropietarioId(((Number) f.get("propietario_id")).longValue());
        m.setNombre(texto(f, "nombre"));
        m.setEspecie(texto(f, "especie"));
        m.setEspecieDetalle(texto(f, "especie_detalle"));
        m.setRaza(texto(f, "raza"));
        Object fecha = f.get("nacimiento");
        m.setNacimiento(fecha == null ? null : LocalDate.parse(fecha
                .toString()));
        m.setPeso((BigDecimal) f.get("peso"));
        m.setNacimientoEstimado(Boolean.TRUE.equals(f
                .get("nacimiento_estimado")));
        m.setSexo(texto(f, "sexo"));
        m.setColor(texto(f, "color"));
        m.setEsterilizado(Boolean.TRUE.equals(f.get("esterilizado")));
        m.setAlergias(texto(f, "alergias"));
        m.setObservaciones(texto(f, "observaciones"));
        return m;
    }

    /**
     *  Ejecuta la operacion de propietarios.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Propietario> propietarios() {
        return datos.consultar("SELECT * FROM propietario ORDER BY "
                + "nombres,id").stream().map(this::propietario).toList();
    }

    /**
     *  Ejecuta la operacion de propietario.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Optional<Propietario> propietario(final long id) {
        return datos.consultar("SELECT * FROM propietario " + "WHERE id=?",
                id).stream().findFirst().map(this::propietario);
    }

    /**
     *  Ejecuta la operacion de dni ocupado.
     *  @param dni Dni
     *  @param excepto Excepto
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public boolean dniOcupado(final String dni, final Long excepto) {
        return !datos.consultar("SELECT id FROM propietario " + "WHERE dni=? "
                + "AND id<>?", dni, excepto == null ? -1 : excepto).isEmpty();
    }

    /**
     *  Persiste .
     *  @param p P
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardar(final Propietario p) {
        Object[] args = {p.getDni(), p.getNombres(), p.getTelefono(), p
                .getCorreo(), p.getDireccion(), p.getDistrito() };
        if (p.getId() == null) {
            return datos.insertar("INSERT INTO "
                    + "propietario(dni,nombres,telefo"
                    + "no,correo,direccion,distrito) " + "VALUES(?,?,?,?,?,?)",
                    args);
        }
        if (datos.ejecutar("UPDATE propietario SET "
                + "dni=?,nombres=?,telefono=?,cor" + "reo=?,dire"
                + "ccion=?,distrito=? WHERE id=?", p.getDni(), p.getNombres(), p
                .getTelefono(), p.getCorreo(), p.getDireccion(), p
                .getDistrito(), p.getId()) != 1) {
            throw new IllegalStateException("El propietario ya no existe.");
        }
        return p.getId();
    }

    /**
     *  Ejecuta la operacion de mascotas.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<Mascota> mascotas() {
        return datos.consultar("SELECT * FROM mascota ORDER BY "
                + "nombre,id").stream().map(this::mascota).toList();
    }

    /**
     *  Ejecuta la operacion de mascota.
     *  @param id Identificador persistente del registro
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Optional<Mascota> mascota(final long id) {
        return datos.consultar("SELECT * FROM mascota WHERE id=?", id)
                .stream().findFirst().map(this::mascota);
    }

    /**
     *  Persiste .
     *  @param m M
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long guardar(final Mascota m) {
        if (m.getId() == null) {
            return datos.insertar("INSERT INTO "
                    + "mascota(propietario_id,nombre,"
                    + "especie,raza,nacimiento,peso,n"
                    + "acimiento_estimado,sexo,color,"
                    + "esterilizado,alergias,observac"
                    + "iones,especie_detalle) "
                    + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?" + ",?)", m
                    .getPropietarioId(), m.getNombre(), m.getEspecie(), m
                    .getRaza(), m.getNacimiento(), m.getPeso(), m
                    .isNacimientoEstimado(), m.getSexo(), m.getColor(), m
                    .isEsterilizado(), m.getAlergias(), m.getObservaciones(),
                    m.getEspecieDetalle());
        }
        if (datos.ejecutar("UPDATE mascota SET "
                + "propietario_id=?,nombre=?,espe" + "cie=?,raza"
                + "=?,nacimiento=?,peso=?,nacimie" + "nto_estima"
                + "do=?,sexo=?,color=?,esteriliza" + "do=?,alerg"
                + "ias=?,observaciones=?,especie_" + "detalle=? "
                + "WHERE id=?", m.getPropietarioId(), m.getNombre(), m
                .getEspecie(), m.getRaza(), m.getNacimiento(), m.getPeso(), m
                .isNacimientoEstimado(), m.getSexo(), m.getColor(), m
                .isEsterilizado(), m.getAlergias(), m.getObservaciones(), m
                .getEspecieDetalle(), m.getId()) != 1) {
            throw new IllegalStateException("La mascota ya no existe.");
        }
        return m.getId();
    }
}

