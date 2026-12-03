package com.vetcuida;

import com.vetcuida.exception.ReglaNegocioException;
import com.vetcuida.model.AccionCita;
import com.vetcuida.model.Rol;
import com.vetcuida.pattern.observer.EventosClinica;
import com.vetcuida.pattern.observer.PublicadorEventos;
import com.vetcuida.repository.AgendaRepository;
import com.vetcuida.service.impl.AgendaServiceImpl;
import com.vetcuida.service.impl.CatalogosServiceImpl;
import com.vetcuida.service.impl.ProfesionalesServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class ReglasAdicionalesTest {
    private ClinicaIntegrationTest fixture;
    private CatalogosServiceImpl catalogos;

    @BeforeEach void preparar() throws Exception {
        fixture = new ClinicaIntegrationTest();
        fixture.iniciar();
        catalogos = new CatalogosServiceImpl(fixture.datos, fixture.sesion, new EventosClinica());
    }

    @ParameterizedTest
    @CsvSource({"-0.01,0", "100.01,0", "0.001,0", "0,-1", "0,101"})
    @DisplayName("Planes: crear y editar rechazan descuentos y prioridades fuera de rango sin persistir")
    void limitesPlan(BigDecimal descuento, int prioridad) {
        long id = catalogos.plan("Plan valido", new BigDecimal("25.50"), 10);
        int cantidad = catalogos.catalogo("Planes").size();
        assertThrows(ReglaNegocioException.class, () -> catalogos.plan("Invalido", descuento, prioridad));
        assertThrows(ReglaNegocioException.class, () -> catalogos.editarPlan(id, "Invalido", descuento, prioridad));
        assertEquals(cantidad, catalogos.catalogo("Planes").size());
        var guardado = fixture.datos.consultar("SELECT nombre,descuento,prioridad FROM plan_membresia WHERE id=?", id).get(0);
        assertEquals("Plan valido", guardado.get("nombre"));
        assertEquals(0, new BigDecimal("25.50").compareTo((BigDecimal) guardado.get("descuento")));
        assertEquals(10, ((Number) guardado.get("prioridad")).intValue());
    }

    @Test @DisplayName("Planes: acepta extremos, permite editarse a si mismo y evita duplicar nombres")
    void planesExtremos() {
        long cero = catalogos.plan("Extremo cero", BigDecimal.ZERO, 0);
        long cien = catalogos.plan("Extremo cien", new BigDecimal("100"), 100);
        catalogos.editarPlan(cero, "Extremo cero", new BigDecimal("100"), 100);
        assertThrows(ReglaNegocioException.class, () -> catalogos.plan("Extremo cien", BigDecimal.ZERO, 0));
        assertThrows(ReglaNegocioException.class, () -> catalogos.editarPlan(cien, "Extremo cero", BigDecimal.ZERO, 0));
        assertThrows(ReglaNegocioException.class, () -> catalogos.plan("Nulo", null, 0));
        assertThrows(ReglaNegocioException.class, () -> catalogos.editarPlan(cien, "Nulo", null, 0));
        assertThrows(ReglaNegocioException.class, () -> catalogos.editarPlan(-1, "Ausente", BigDecimal.ZERO, 0));
    }

    @Test @DisplayName("Catalogos: rechaza especie y registro inexistente y restringe cambios por rol")
    void catalogosInvalidos() {
        assertThrows(ReglaNegocioException.class, () -> catalogos.vacuna("Prueba", "AVE"));
        assertThrows(ReglaNegocioException.class, () -> catalogos.editarVacuna(-1, "Prueba", "AVE"));
        assertThrows(ReglaNegocioException.class, () -> catalogos.editarVacuna(-1, "Prueba", "PERRO"));
        assertThrows(IllegalArgumentException.class, () -> catalogos.catalogo("Desconocido"));
        fixture.sesion.iniciar("recepcion", Rol.RECEPCION);
        assertThrows(ReglaNegocioException.class, () -> catalogos.catalogo("Vacunas"));
        assertThrows(ReglaNegocioException.class, () -> catalogos.plan("No autorizado", BigDecimal.ZERO, 0));
    }

    @Test @DisplayName("Agenda: rechaza fechas nulas, acciones incompletas y citas inexistentes sin crear consultas")
    void agendaInvalida() {
        var agenda = new AgendaServiceImpl(fixture.datos, fixture.sesion, new EventosClinica());
        long mascota = fixture.mascota();
        long vet = fixture.vet();
        assertThrows(ReglaNegocioException.class, () -> agenda.cita(mascota, vet, null, "Control"));
        assertThrows(ReglaNegocioException.class, () -> agenda.reprogramar(-1, null));
        assertThrows(ReglaNegocioException.class, () -> agenda.reprogramar(-1, LocalDateTime.now().plusDays(5)));
        assertThrows(ReglaNegocioException.class, () -> agenda.cambiarCita(-1, (AccionCita) null));
        assertThrows(ReglaNegocioException.class, () -> agenda.cambiarCita(-1, AccionCita.ATENDER));
        assertThrows(ReglaNegocioException.class, () -> agenda.cambiarCita(-1, AccionCita.CONFIRMAR));
        assertThrows(ReglaNegocioException.class, () -> agenda.atender(-1, "Normal", "Control"));
        assertTrue(fixture.datos.consultar("SELECT id FROM consulta_veterinaria").isEmpty());
        assertTrue(fixture.datos.consultar("SELECT id FROM cita").isEmpty());
    }

    @Test @DisplayName("Agenda: detecta una modificacion concurrente y no publica un cambio que no se guardo")
    void conflictoConcurrente() {
        AgendaRepository repositorio = (AgendaRepository) java.lang.reflect.Proxy.newProxyInstance(
                AgendaRepository.class.getClassLoader(), new Class<?>[] {AgendaRepository.class},
                (proxy, metodo, argumentos) -> switch (metodo.getName()) {
                    case "buscarEstado" -> List.of(Map.of("estado", "PROGRAMADA"));
                    case "cambiarEstado" -> 0;
                    default -> throw new UnsupportedOperationException("Operacion inesperada: " + metodo.getName());
                });
        AtomicInteger publicaciones = new AtomicInteger();
        PublicadorEventos eventos = publicaciones::incrementAndGet;
        var agenda = new AgendaServiceImpl(fixture.datos, fixture.sesion, eventos, repositorio);
        var error = assertThrows(ReglaNegocioException.class, () -> agenda.cambiarCita(15, AccionCita.CONFIRMAR));
        assertTrue(error.getMessage().contains("Actualice"));
        assertEquals(0, publicaciones.get());
    }

    @Test @DisplayName("Veterinarios: evita especialidades y colegiaturas duplicadas y conserva la ficha")
    void profesionalesInvalidos() {
        var profesionales = new ProfesionalesServiceImpl(fixture.datos, fixture.sesion, new EventosClinica());
        long especialidad = profesionales.especialidad("Especialidad de prueba", "Descripcion");
        assertThrows(ReglaNegocioException.class, () -> profesionales.especialidad("Especialidad de prueba", "Otra"));
        assertThrows(ReglaNegocioException.class, () -> profesionales.actualizar(fixture.vet(), "Prueba", "", -1L));
        assertThrows(ReglaNegocioException.class, () -> profesionales.actualizar(-1, "Prueba", "", especialidad));
        profesionales.actualizar(fixture.vet(), "Veterinario actualizado", "", null);
        var fila = profesionales.veterinarios().stream().filter(f -> ((Number) f.get("id")).longValue() == fixture.vet()).findFirst().orElseThrow();
        assertEquals("Veterinario actualizado", fila.get("nombres"));
    }

    @Test @DisplayName("Observer: un observador defectuoso no impide avisar al siguiente; cerrar elimina la suscripcion")
    void observadoresIndependientes() throws Exception {
        var eventos = new EventosClinica();
        AtomicInteger avisos = new AtomicInteger();
        AutoCloseable defectuoso = eventos.suscribir(() -> { throw new IllegalStateException("Fallo simulado de una vista"); });
        AutoCloseable sano = eventos.suscribir(avisos::incrementAndGet);
        eventos.publicar();
        assertEquals(1, avisos.get());
        defectuoso.close();
        sano.close();
        eventos.publicar();
        assertEquals(1, avisos.get());
    }
}
