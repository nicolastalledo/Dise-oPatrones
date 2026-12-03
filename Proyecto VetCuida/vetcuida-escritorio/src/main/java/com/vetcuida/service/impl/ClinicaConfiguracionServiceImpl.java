package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.ClinicaVeterinaria;
import com.vetcuida.model.Rol;
import com.vetcuida.repository.ClinicaRepository;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.impl.ClinicaRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.ClinicaConfiguracionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import static com.vetcuida.validation.Validaciones.requerido;
import static com.vetcuida.validation.Validaciones.texto;

/**
 * Componente de clinica configuracion service impl.
 */
@Service
public final class ClinicaConfiguracionServiceImpl implements
        ClinicaConfiguracionService {

    /**
     * Valor de longitud maxima 200.
     */
    private static final int LONGITUD_MAXIMA_200 = 200;

    /**
     * Valor de longitud maxima 11.
     */
    private static final int LONGITUD_MAXIMA_11 = 11;

    /**
     * Valor de longitud maxima 150.
     */
    private static final int LONGITUD_MAXIMA_150 = 150;

    /**
     * Puerto de persistencia del modulo.
     */
    private final ClinicaRepository repositorio;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorRepositorio Valor repositorio
     * @param valorSesion Valor sesion
     */
    @Autowired
    public ClinicaConfiguracionServiceImpl(final ClinicaRepository
            valorRepositorio, final Sesion valorSesion) {
        this.repositorio = valorRepositorio;
        this.sesion = valorSesion;
    }

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param datos Acceso JDBC compartido y contexto transaccional
     * @param valorSesion Valor sesion
     */
    public ClinicaConfiguracionServiceImpl(final DatosRepository datos, final
            Sesion valorSesion) {
        this(new ClinicaRepositoryJdbc(datos), valorSesion);
    }

    /**
     *  Ejecuta la operacion de obtener.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public ClinicaVeterinaria obtener() {
        sesion.exigir(Rol.values());
        return repositorio.obtener();
    }

    /**
     *  Persiste .
     *  @param clinica Clinica
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void guardar(final ClinicaVeterinaria clinica) {
        sesion.exigir(Rol.ADMINISTRADOR);
        String nombre = requerido(clinica.getNombre(), "Nombre",
                LONGITUD_MAXIMA_150);
        String ruc = texto(clinica.getRuc(), "RUC", LONGITUD_MAXIMA_11, false);
        String direccion = texto(clinica.getDireccion(), "Direccion",
                LONGITUD_MAXIMA_200, false);
        if (!ruc.isEmpty() && !ruc.matches("[0-9]{11}")) {
            throw new ReglaNegocioException("RUC opcional: 11 digitos.");
        }
        var registro = new ClinicaVeterinaria();
        registro.setId(1L);
        registro.setNombre(nombre);
        registro.setRuc(ruc);
        registro.setDireccion(direccion);
        repositorio.guardar(registro);
    }
}

