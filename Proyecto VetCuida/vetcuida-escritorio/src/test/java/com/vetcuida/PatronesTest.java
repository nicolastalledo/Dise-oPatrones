package com.vetcuida;
import com.vetcuida.pattern.singleton.*;
import com.vetcuida.pattern.decorator.*;
import com.vetcuida.pattern.bridge.*;
import com.vetcuida.pattern.factory.*;
import com.vetcuida.pattern.memento.*;
import com.vetcuida.pattern.observer.*;
import com.vetcuida.pattern.state.*;
import com.vetcuida.model.EstadoCita;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
class PatronesTest {
    @Test @DisplayName("Singleton: distintas llamadas comparten identidad") void singleton() {
        assertSame(ConfiguracionVetCuida.getInstance(),ConfiguracionVetCuida.getInstance());
    }
    @Test @DisplayName("Decorator: combina prestaciones y conserva precios exactos") void decorator() {
        Prestacion p=new ConCuracion(new ConAnalisis(new ConsultaBase()));
        assertEquals(new BigDecimal("95.00"),p.precio());
        assertTrue(p.descripcion().contains("Curacion"));
    }
    @Test @DisplayName("Factory Method y Bridge: documentos y formatos varian independientemente") void documentos() {
        CreadorDocumento ficha=new CreadorFicha(),constancia=new CreadorConstancia();
        assertTrue(ficha.emitir(new Texto(),"Luna").startsWith("VetCuida - Ficha"));
        assertTrue(constancia.emitir(new Html(),"<script>").contains("&lt;script&gt;"));
        assertFalse(constancia.emitir(new Html(),"<script>").contains("<script>"));
        assertTrue(ficha.emitir(new Html(),"Luna").contains("<!doctype html>"));
    }
    @Test @DisplayName("Memento y pila LIFO: restaura borradores del mas reciente al anterior") void memento() {
        var b=new BorradorConsulta();
        var h=new HistorialBorrador();
        b.editar("A");
        h.guardar(b);
        b.editar("B");
        h.guardar(b);
        b.editar("C");
        assertTrue(h.restaurar(b));
        assertEquals("B",b.texto());
        assertTrue(h.restaurar(b));
        assertEquals("A",b.texto());
        assertFalse(h.restaurar(b));
    }
    @Test @DisplayName("Observer: notifica y permite cancelar una suscripcion") void observer() throws Exception {
        var e=new EventosClinica();
        var n=new AtomicInteger();
        var sus=e.suscribir(n::incrementAndGet);
        e.publicar();
        sus.close();
        e.publicar();
        assertEquals(1,n.get());
    }
    @Test @DisplayName("State: no permite atender una cita sin confirmar") void state() {
        assertThrows(RuntimeException.class,()->EstadoDeCita.de(EstadoCita.PROGRAMADA).atender());
    }
}
