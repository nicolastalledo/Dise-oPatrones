package com.vetcuida.service.impl;

import com.vetcuida.dto.LineaReceta;
import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.DetalleReceta;
import com.vetcuida.model.Medicamento;
import com.vetcuida.model.Receta;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.RecetasRepository;
import com.vetcuida.repository.impl.RecetasRepositoryJdbc;
import com.vetcuida.security.Sesion;
import com.vetcuida.service.RecetasService;
import com.vetcuida.validation.Validaciones;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Componente de recetas service impl.
 */
@Service
public final class RecetasServiceImpl implements RecetasService {

    /**
     * Valor de limite receta 30.
     */
    private static final int LIMITE_RECETA_30 = 30;

    /**
     * Valor de limite receta 1000.
     */
    private static final int LIMITE_RECETA_1000 = 1000;

    /**
     * Valor de longitud maxima 80.
     */
    private static final int LONGITUD_MAXIMA_80 = 80;

    /**
     * Valor de longitud maxima 100.
     */
    private static final int LONGITUD_MAXIMA_100 = 100;

    /**
     * Valor de longitud maxima 120.
     */
    private static final int LONGITUD_MAXIMA_120 = 120;

    /**
     * Puerto de persistencia del modulo.
     */
    private final RecetasRepository repositorio;

    /**
     * Inicializa las dependencias y el estado del componente.
     * @param valorDatos Valor datos
     * @param valorSesion Valor sesion
     * @param valorEventos Valor eventos
     * @param valorRepositorio Valor repositorio
     */
    @Autowired
    public RecetasServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos, final
            RecetasRepository valorRepositorio) {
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
    public RecetasServiceImpl(final DatosRepository valorDatos, final Sesion
            valorSesion, final PublicadorEventos valorEventos) {
        this(valorDatos, valorSesion, valorEventos, new
                RecetasRepositoryJdbc(valorDatos));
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
     * Ejecuta la operacion de texto.
     * @param s S
     * @param max Max
     * @return resultado de la operacion
     */
    private String texto(final String s, final int max) {
        return Validaciones.requerido(s, "Campo", max);
    }

    /**
     * Ejecuta la operacion de existe.
     * @param tabla Tabla
     * @param id Identificador persistente del registro
     */
    private void existe(final String tabla, final long id) {
        if (repositorio.buscarRegistro1(tabla, id).isEmpty()) {
            throw new ReglaNegocioException("Registro inexistente.");
        }
    }

    /**
     *  Ejecuta la operacion de medicamento.
     *  @param nombre Nombre utilizado para identificar el registro
     *  @param presentacion Presentacion
     *  @param concentracion Concentracion
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long medicamento(final String nombre, final String presentacion,
            final String concentracion) {
        sesion.exigirClinico();
        String n = texto(nombre, LONGITUD_MAXIMA_120);
        String p = texto(presentacion, LONGITUD_MAXIMA_100);
        String c = texto(concentracion, LONGITUD_MAXIMA_80);
        long id = repositorio.guardarMedicamento2(Medicamento.paraRegistro1(n,
                p, c));
        eventos.publicar();
        return id;
    }

    /**
     *  Ejecuta la operacion de receta.
     *  @param consulta Consulta
     *  @param observaciones Observaciones
     *  @param lineas Lineas
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public long receta(final long consulta, final String observaciones, final
            List<LineaReceta> lineas) {
        sesion.exigirClinico();
        existe("consulta_veterinaria", consulta);
        String obs = observaciones == null ? "" : observaciones.strip();
        if (obs.length() > LIMITE_RECETA_1000 || lineas == null || lineas
                .isEmpty() || lineas.size() > LIMITE_RECETA_30) {
            throw new ReglaNegocioException("La receta requiere de 1 a 30 "
                    + "medicamentos y observaciones "
                    + "de hasta 1000 caracteres.");
        }
        List<LineaReceta> copia = List.copyOf(lineas);
        for (var l : copia) {
            existe("medicamento", l.medicamento());
            texto(l.dosis(), LONGITUD_MAXIMA_100);
            texto(l.frecuencia(), LONGITUD_MAXIMA_100);
            texto(l.duracion(), LONGITUD_MAXIMA_100);
        }
        long id = datos.enTransaccion(d -> {
            long r = repositorio.guardarReceta3(Receta.paraRegistro1(((Number)
                    (Object) (consulta)).longValue(), LocalDate.now(), obs));
            for (var l : copia) {
                repositorio.guardarDetalleReceta4(DetalleReceta
                        .paraRegistro1(((Number) (Object) (r)).longValue(),
                        ((Number) (Object) (l.medicamento())).longValue(), l
                        .dosis().strip(), l.frecuencia().strip(), l.duracion()
                        .strip()));
            }
            return r;
        });
        eventos.publicar();
        return id;
    }
}

