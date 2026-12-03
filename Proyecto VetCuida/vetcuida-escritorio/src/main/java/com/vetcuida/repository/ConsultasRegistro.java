package com.vetcuida.repository;

/**
 * Closed catalog: no table identifier received from the user is concatenated
 * into SQL.
 */
public final class ConsultasRegistro {

    /**
     * Inicializa las dependencias y el estado del componente.
     */
    private ConsultasRegistro() {
    }

    /**
     * Ejecuta la operacion de por id.
     * @param tabla Tabla
     * @param completo Completo
     * @return resultado de la operacion
     */
    public static String porId(final String tabla, final boolean completo) {
        return completo ? completa(tabla) : identidad(tabla);
    }

    /**
     * Ejecuta la operacion de completa.
     * @param tabla Tabla
     * @return resultado de la operacion
     */
    private static String completa(final String tabla) {
        return switch (tabla) {
            case "mascota" ->
                "SELECT * FROM mascota WHERE id=?";
            case "veterinario" ->
                "SELECT * FROM veterinario " + "WHERE id=?";
            case "vacuna" ->
                "SELECT * FROM vacuna WHERE id=?";
            case "propietario" ->
                "SELECT * FROM propietario " + "WHERE id=?";
            case "plan_membresia" ->
                "SELECT * FROM plan_membresia " + "WHERE id=?";
            case "consulta_veterinaria" ->
                "SELECT * FROM " + "consulta_veterinaria WHERE " + "id=?";
            case "medicamento" ->
                "SELECT * FROM medicamento " + "WHERE id=?";
            case "presupuesto" ->
                "SELECT * FROM presupuesto " + "WHERE id=?";
            default ->
                throw new IllegalArgumentException("Tabla no autorizada");
        };
    }

    /**
     * Ejecuta la operacion de identidad.
     * @param tabla Tabla
     * @return resultado de la operacion
     */
    private static String identidad(final String tabla) {
        return switch (tabla) {
            case "mascota" ->
                "SELECT id FROM mascota WHERE id=?";
            case "veterinario" ->
                "SELECT id FROM veterinario " + "WHERE id=?";
            case "vacuna" ->
                "SELECT id FROM vacuna WHERE id=?";
            case "propietario" ->
                "SELECT id FROM propietario " + "WHERE id=?";
            case "plan_membresia" ->
                "SELECT id FROM plan_membresia " + "WHERE id=?";
            case "consulta_veterinaria" ->
                "SELECT id FROM " + "consulta_veterinaria " + "WHERE id=?";
            case "medicamento" ->
                "SELECT id FROM medicamento " + "WHERE id=?";
            case "presupuesto" ->
                "SELECT id FROM presupuesto " + "WHERE id=?";
            default ->
                throw new IllegalArgumentException("Tabla no autorizada");
        };
    }
}

