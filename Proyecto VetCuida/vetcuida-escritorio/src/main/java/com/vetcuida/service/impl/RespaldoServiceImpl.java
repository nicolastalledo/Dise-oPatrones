package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.Rol;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.RespaldoService;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Componente de respaldo service impl.
 */
@Service
@RequiredArgsConstructor
public final class RespaldoServiceImpl implements RespaldoService {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     * Identidad y permisos de la sesion actual.
     */
    private final Sesion sesion;

    /**
     *  Ejecuta la operacion de crear.
     *  @param destino Destino
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public void crear(final Path destino) {
        sesion.exigir(Rol.ADMINISTRADOR);
        Path archivo = destino.toAbsolutePath().normalize();
        if (!archivo.getFileName().toString().toLowerCase(Locale.ROOT)
                .endsWith(".sql")) {
            throw new
                    ReglaNegocioException("El respaldo debe terminar en .sql.");
        }
        if (Files.exists(archivo)) {
            throw new ReglaNegocioException("Elija un nombre nuevo: no se "
                    + "reemplazan respaldos " + "existentes.");
        }
        try {
            Files.createDirectories(archivo.getParent());
            datos.consultar("SCRIPT TO '" + archivo.toString().replace("'",
                    "''") + "'");
            if (!Files.isRegularFile(archivo) || Files.size(archivo) == 0) {
                throw new IllegalStateException("No se genero el respaldo.");
            }
        } catch (IOException e) {
            throw new
                    IllegalStateException("No se pudo escribir el respaldo.",
                    e);
        }
    }
}

