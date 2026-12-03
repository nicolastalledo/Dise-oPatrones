package com.vetcuida.service.impl;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.pattern.bridge.Html;
import com.vetcuida.pattern.bridge.Texto;
import com.vetcuida.pattern.factory.CreadorConstancia;
import com.vetcuida.pattern.factory.CreadorDocumento;
import com.vetcuida.pattern.factory.CreadorFicha;
import com.vetcuida.pattern.proxy.HistorialClinico;
import com.vetcuida.service.ClinicaConfiguracionService;
import com.vetcuida.service.DocumentosService;
import com.vetcuida.service.EdadMascota;
import com.vetcuida.service.PacientesService;
import java.time.LocalDate;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Componente de documentos service impl.
 */
@Service
@RequiredArgsConstructor
public final class DocumentosServiceImpl implements DocumentosService {

    /**
     * Pacientes.
     */
    private final PacientesService pacientes;

    /**
     * Historial.
     */
    private final HistorialClinico historial;

    /**
     * Configuracion.
     */
    private final ClinicaConfiguracionService configuracion;

    /**
     *  Ejecuta la operacion de generar.
     *  @param id Identificador persistente del registro
     *  @param constancia Constancia
     *  @param html Html
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String generar(final long id, final boolean constancia, final
            boolean html) {
        var m = pacientes.mascota(id);
        var p = pacientes.propietario(m.getPropietarioId());
        var clinica = configuracion.obtener();
        String cuerpo = "Clinica: " + clinica.getNombre() + "\nRUC: "
                + clinica.getRuc() + "\nDireccion: " + clinica.getDireccion()
                + "\nPaciente: " + m.getNombre() + "\nEspecie: " + m
                .getEspecieVisible() + "\nRaza: " + m.getRaza()
                + "\nNacimiento: " + Objects.toString(m.getNacimiento(),
                "No registrado") + "\nEdad: " + EdadMascota.describir(m
                .getNacimiento(), m.isNacimientoEstimado(), LocalDate.now())
                + "\nSexo: " + m.getSexo() + "\nPeso kg: " + Objects.toString(m
                .getPeso(), "No registrado") + "\nPropietario: " + p
                .getNombres() + "\nTelefono: " + p.getTelefono()
                + "\nCorreo: " + p.getCorreo() + "\nDomicilio: " + p
                .getDireccion() + "\nDistrito: " + p.getDistrito()
                + "\nEmision: " + LocalDate.now();
        CreadorDocumento creador = new CreadorFicha();
        if (constancia) {
            var consultas = historial.consultar(id);
            if (consultas.isEmpty()) {
                throw new
                        ReglaNegocioException("La mascota no tiene consultas "
                        + "registradas.");
            }
            var c = consultas.get(0);
            StringBuilder texto = new StringBuilder(cuerpo);
            c.forEach((k, v) -> texto.append('\n').append(k).append(": ")
                    .append(v));
            cuerpo = texto.toString();
            creador = new CreadorConstancia();
        }
        return creador.emitir(html ? new Html() : new Texto(), cuerpo);
    }
}

