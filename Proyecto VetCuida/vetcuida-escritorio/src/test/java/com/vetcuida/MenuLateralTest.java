package com.vetcuida;
import com.vetcuida.ui.component.MenuLateral;import com.vetcuida.model.Rol;import javax.swing.*;import java.awt.*;import java.util.*;import java.util.List;import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;
class MenuLateralTest {
 private List<Component> todos(Container c){List<Component> r=new ArrayList<>();for(Component x:c.getComponents()){r.add(x);if(x instanceof Container hijo)r.addAll(todos(hijo));}return r;}
 private void layout(Container c){c.doLayout();for(Component x:c.getComponents())if(x instanceof Container hijo)layout(hijo);}
 @Test @DisplayName("Menu: cinco categorias, cerradas al inicio y una sola abierta")void acordeon()throws Exception{SwingUtilities.invokeAndWait(()->{var menu=new MenuLateral(Rol.ADMINISTRADOR,m->{},()->{},()->{});assertEquals(5,todos(menu).stream().filter(c->c instanceof JToggleButton).count());assertFalse(menu.grupoAbierto("Pacientes"));menu.desplegar("Pacientes",true);assertTrue(menu.grupoAbierto("Pacientes"));menu.desplegar("Atencion clinica",true);assertFalse(menu.grupoAbierto("Pacientes"));assertTrue(menu.grupoAbierto("Atencion clinica"));menu.seleccionar("Inicio");assertFalse(menu.grupoAbierto("Atencion clinica"));});}
 @Test @DisplayName("Menu: permisos por rol y chip sin boton independiente")void permisos()throws Exception{SwingUtilities.invokeAndWait(()->{var recepcion=new MenuLateral(Rol.RECEPCION,m->{},()->{},()->{});assertTrue(recepcion.modulosVisibles().contains("Mascotas"));assertFalse(recepcion.modulosVisibles().contains("Consultas"));assertFalse(recepcion.modulosVisibles().contains("Administracion"));assertFalse(recepcion.modulosVisibles().contains("Chips"));var vet=new MenuLateral(Rol.VETERINARIO,m->{},()->{},()->{});assertTrue(vet.modulosVisibles().contains("Recetas"));assertFalse(vet.modulosVisibles().contains("Membresias"));});}
 @Test @DisplayName("Menu pequeno: scroll disponible y sesion siempre visible fuera del desplazamiento")void scroll()throws Exception{SwingUtilities.invokeAndWait(()->{var claves=new java.util.concurrent.atomic.AtomicInteger();var salida=new java.util.concurrent.atomic.AtomicInteger();var menu=new MenuLateral(Rol.ADMINISTRADOR,m->{},claves::incrementAndGet,salida::incrementAndGet);menu.setSize(265,440);menu.desplegar("Atencion clinica",true);layout(menu);JScrollPane scroll=(JScrollPane)todos(menu).stream().filter(c->c instanceof JScrollPane).findFirst().orElseThrow();assertTrue(scroll.getVerticalScrollBar().isVisible());for(Component c:todos(menu))if(c instanceof JButton boton&&(boton.getText().equals("Cambiar mi clave")||boton.getText().equals("Cerrar sesion"))){assertFalse(SwingUtilities.isDescendingFrom(boton,scroll));Rectangle bounds=SwingUtilities.convertRectangle(boton.getParent(),boton.getBounds(),menu);assertTrue(bounds.y>=0&&bounds.y+bounds.height<=menu.getHeight());boton.doClick();}assertEquals(1,claves.get());assertEquals(1,salida.get());});}
 @Test @DisplayName("Menu: seleccion de subopcion navega y queda resaltada")void navegacion()throws Exception{SwingUtilities.invokeAndWait(()->{var destino=new java.util.concurrent.atomic.AtomicReference<String>();var menu=new MenuLateral(Rol.ADMINISTRADOR,destino::set,()->{},()->{});menu.desplegar("Pacientes",true);JButton mascotas=(JButton)todos(menu).stream().filter(c->c instanceof JButton b&&b.getText().equals("Mascotas")).findFirst().orElseThrow();mascotas.doClick();assertEquals("Mascotas",destino.get());assertEquals(Color.WHITE,mascotas.getForeground());assertTrue(menu.grupoAbierto("Pacientes"));});}
 @Test @DisplayName("Menu: renderiza contenido y conserva dimensiones al guardar PNG")
 void render() throws Exception {
     var referencia = new java.util.concurrent.atomic.AtomicReference<java.awt.image.BufferedImage>();
     SwingUtilities.invokeAndWait(() -> {
         var menu = new MenuLateral(Rol.ADMINISTRADOR, m -> {}, () -> {}, () -> {});
         menu.setSize(265, 620);
         menu.desplegar("Atencion clinica", true);
         layout(menu);
         var imagen = new java.awt.image.BufferedImage(265, 620,
                 java.awt.image.BufferedImage.TYPE_INT_RGB);
         var graficos = imagen.createGraphics();
         try {
             menu.printAll(graficos);
         } finally {
             graficos.dispose();
         }
         referencia.set(imagen);
     });
     var imagen = referencia.get();
     assertNotNull(imagen);
     assertEquals(265, imagen.getWidth());
     assertEquals(620, imagen.getHeight());
     var colores = new java.util.HashSet<Integer>();
     for (int y = 0; y < imagen.getHeight(); y += 10) {
         for (int x = 0; x < imagen.getWidth(); x += 10) {
             colores.add(imagen.getRGB(x, y));
         }
     }
     assertTrue(colores.size() > 1, "El menu debe pintar contenido, no una imagen uniforme");
     var ruta = java.nio.file.Path.of("target/qa/menu-final.png");
     java.nio.file.Files.createDirectories(ruta.getParent());
     assertTrue(javax.imageio.ImageIO.write(imagen, "png", ruta.toFile()));
     var guardada = javax.imageio.ImageIO.read(ruta.toFile());
     assertNotNull(guardada);
     assertEquals(imagen.getWidth(), guardada.getWidth());
     assertEquals(imagen.getHeight(), guardada.getHeight());
 }
}
