package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.ChipIdentificacion;
import com.vetcuida.model.Mascota;
import com.vetcuida.model.Rol;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.IdentificacionRepository;
import com.vetcuida.repository.PacientesRepository;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.IdentificacionService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Componente de identificacion service impl.
 */
@Service
@RequiredArgsConstructor
public final class IdentificacionServiceImpl implements IdentificacionService {

    /**
     * Puerto de persistencia del modulo.
     */
    private final IdentificacionRepository repositorio;

    /**
     * Pacientes.
     */
    private final PacientesRepository pacientes;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Publicador de cambios para actualizar las vistas.
     */
    private final PublicadorEventos eventos;

    /**
     *  Ejecuta la operacion de chip.
     *  @param mascota Mascota
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Optional<ChipIdentificacion> chip(final long mascota) {
        sesion.exigir(Rol.values());
        return repositorio.deMascota(mascota);
    }

    /**
     *  Ejecuta la operacion de chips.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<ChipIdentificacion> chips() {
        sesion.exigir(Rol.values());
        return repositorio.listar();
    }

    /**
     * Ejecuta la operacion de numero.
     * @param nEntrada N entrada
     * @return resultado de la operacion
     */
    private String numero(final String nEntrada) {
        String n = nEntrada;
        n = n == null ? "" : n.strip();
        if (!n.matches("[0-9]{15}")) {
            throw new ReglaNegocioException("Indique el numero de chip de "
                    + "15 digitos. Se conservan los " + "ceros iniciales.");
        }
        return n;
    }

    /**
     *  Consulta .
     *  @param n N
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Optional<Mascota> buscar(final String n) {
        sesion.exigir(Rol.values());
        return repositorio.mascotaDeNumero(numero(n))
                .flatMap(pacientes::mascota);
    }

    /**
     *  Persiste .
     *  @param mascota Mascota
     *  @param n N
     *  @param fecha Fecha
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void guardar(final long mascota, final String n, final LocalDate
            fecha) {
        sesion.exigir(Rol.ADMINISTRADOR, Rol.RECEPCION);
        String valor = numero(n);
        if (pacientes.mascota(mascota).isEmpty()) {
            throw new ReglaNegocioException("Mascota inexistente.");
        }
        if (fecha != null && fecha.isAfter(LocalDate.now())) {
            throw new ReglaNegocioException("La implantacion no puede ser "
                    + "futura.");
        }
        var otra = repositorio.mascotaDeNumero(valor);
        if (otra.isPresent() && otra.get() != mascota) {
            throw new ReglaNegocioException("El chip ya esta asociado a "
                    + "otra mascota.");
        }
        var chip = new ChipIdentificacion();
        chip.setMascotaId(mascota);
        chip.setNumero(valor);
        chip.setFechaImplantacion(fecha);
        repositorio.guardar(chip);
        eventos.publicar();
    }
}

