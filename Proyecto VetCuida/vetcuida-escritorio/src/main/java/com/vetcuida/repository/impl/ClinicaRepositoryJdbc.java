package com.vetcuida.repository.impl;

import com.vetcuida.model.ClinicaVeterinaria;
import com.vetcuida.repository.ClinicaRepository;
import com.vetcuida.repository.DatosRepository;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de clinica repository jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class ClinicaRepositoryJdbc implements ClinicaRepository {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     *  Ejecuta la operacion de obtener.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public ClinicaVeterinaria obtener() {
        var clinica = new ClinicaVeterinaria();
        clinica.setId(1L);
        clinica.setNombre("Clinica veterinaria");
        clinica.setRuc("");
        clinica.setDireccion("");
        var filas = datos.consultar("SELECT nombre,ruc,direccion FROM "
                + "clinica_veterinaria WHERE id=1");
        if (!filas.isEmpty()) {
            var fila = filas.get(0);
            clinica.setNombre(Objects.toString(fila.get("nombre"), ""));
            clinica.setRuc(Objects.toString(fila.get("ruc"), ""));
            clinica.setDireccion(Objects.toString(fila.get("direccion"), ""));
        }
        return clinica;
    }

    /**
     *  Persiste .
     *  @param clinica Clinica
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void guardar(final ClinicaVeterinaria clinica) {
        datos.ejecutar("MERGE INTO " + "clinica_veterinaria(id,nombre,"
                + "ruc,direcc" + "ion) KEY(id) VALUES(1,?,?,?)", clinica
                .getNombre(), clinica.getRuc(), clinica.getDireccion());
    }
}

