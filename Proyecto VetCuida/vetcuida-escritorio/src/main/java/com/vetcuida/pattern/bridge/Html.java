package com.vetcuida.pattern.bridge;

/**
 * Componente de html.
 */
public final class Html implements Representacion {

    /**
     * Ejecuta la operacion de escapar.
     * @param s S
     * @return resultado de la operacion
     */
    private String escapar(final String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">",
                "&gt;").replace("\"", "&quot;");
    }

    /**
     *  Ejecuta la operacion de representar.
     *  @param titulo Titulo
     *  @param contenido Contenedor del modulo seleccionado
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String representar(final String titulo, final String contenido) {
        return "<!doctype html><html " + "lang='es'><meta "
                + "charset='utf-8'><title>" + escapar(titulo)
                + "</title><body><h1>" + escapar(titulo) + "</h1><pre>"
                + escapar(contenido) + "</pre></body></html>";
    }

    /**
     *  Ejecuta la operacion de extension.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public String extension() {
        return ".html";
    }
}

