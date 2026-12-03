package com.vetcuida.repository.impl;

import com.vetcuida.model.Rol;
import com.vetcuida.repository.CatalogoLecturas;
import com.vetcuida.repository.DatosRepository;
import com.vetcuida.repository.LecturaModulo;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Componente de catalogo lecturas jdbc.
 */
@Repository
@RequiredArgsConstructor
public final class CatalogoLecturasJdbc implements CatalogoLecturas {

    /**
     * Acceso JDBC compartido y contexto transaccional.
     */
    private final DatosRepository datos;

    /**
     * Datos inmutables de lectura sql.
     * @param nombre Nombre utilizado para identificar el registro
     * @param roles Roles
     * @param datos Acceso JDBC compartido y contexto transaccional
     * @param sql Sql
     */
    private record LecturaSql(String nombre, Set<Rol> roles, DatosRepository
            datos, String sql) implements LecturaModulo {

        /**
         *  Ejecuta la operacion de leer.
         *  @return resultado de la operacion
         * @implSpec Las subclases conservan el contrato del caso de uso.
         */
        public List<Map<String, Object>> leer() {
            return datos.consultar(sql);
        }
    }

    /**
     *  Ejecuta la operacion de modulos.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public List<LecturaModulo> modulos() {
        return List.of(new LecturaSql("Propietarios", Set.of(Rol.values()),
                datos, "SELECT id,dni,nombres,telefono " + "FROM "
                + "propietario ORDER BY nombres"), new LecturaSql("Mascotas",
                Set.of(Rol.values()), datos, "SELECT m.id,m.nombre,m.especie"
                + ",m.raza,p." + "nombres AS propietario FROM " + "mascota m "
                + "JOIN propietario p ON " + "p.id=m.propietario_id ORDER BY "
                + "m.nombre"), new LecturaSql("Agenda", Set.of(Rol.values()),
                datos, "SELECT c.id,c.fecha,m.nombre AS "
                + "mascota,v.nombres AS " + "veterinario,c.motivo,c.estado "
                + "FROM cita " + "c JOIN mascota m ON " + "m.id=c.mascota_id "
                + "JOIN veterinario v ON " + "v.id=c.veterinario_id ORDER BY "
                + "c.fecha"), new LecturaSql("Membresias", Set.of(Rol.values()),
                datos, "SELECT m.id,p.nombres AS "
                + "propietario,pl.nombre AS " + "plan,pl.descuento,m.inicio,m.v"
                + "encimiento" + ",CASE WHEN CURRENT_DATE "
                + "BETWEEN m.inicio " + "AND m.vencimiento THEN "
                + "'VIGENTE' ELSE " + "'NO VIGENTE' END AS estado FROM "
                + "membresia m JOIN propietario p ON "
                + "p.id=m.propietario_id JOIN " + "plan_membresia pl ON "
                + "pl.id=m.plan_id"), new LecturaSql("Veterinarios", Set.of(Rol
                .values()), datos, "SELECT v.id,v.nombres FROM "
                + "veterinario v " + "LEFT JOIN usuario u ON "
                + "u.id=v.usuario_id " + "WHERE v.usuario_id IS NULL OR "
                + "u.activo=TRUE ORDER BY v.nombres"), new LecturaSql("Planes",
                Set.of(Rol.values()), datos, "SELECT id,nombre,descuento,pri"
                + "oridad " + "FROM plan_membresia ORDER BY " + "prioridad"),
                new LecturaSql("Vacunas", Set.of(Rol.values()), datos,
                "SELECT id,nombre,especie FROM " + "vacuna "
                + "ORDER BY nombre"), new LecturaSql("Vacunaciones", Set.of(Rol
                .ADMINISTRADOR, Rol.VETERINARIO), datos,
                "SELECT r.id,m.nombre AS " + "mascota,v.nombre "
                + "AS vacuna,r.aplicacion,r.proxi" + "ma_dosis,r"
                + ".lote FROM registro_vacunacion " + "r JOIN "
                + "mascota m ON m.id=r.mascota_id " + "JOIN "
                + "vacuna v ON v.id=r.vacuna_id " + "ORDER BY "
                + "r.proxima_dosis"), new LecturaSql("Consultas", Set.of(Rol
                .ADMINISTRADOR, Rol.VETERINARIO), datos,
                "SELECT c.id,c.fecha,m.nombre AS " + "mascota,v.nombres AS "
                + "veterinario,c.motivo,c.diagnos" + "tico,c.ind"
                + "icaciones FROM " + "consulta_veterinaria c "
                + "JOIN mascota m ON " + "m.id=c.mascota_id JOIN "
                + "veterinario v ON " + "v.id=c.veterinario_id "
                + "ORDER BY c.fecha DESC"), new LecturaSql("Tratamientos", Set
                .of(Rol.ADMINISTRADOR, Rol.VETERINARIO), datos,
                "SELECT t.id,m.nombre AS " + "mascota,c.id AS "
                + "consulta,t.descripcion,t.inici" + "o,t.fin "
                + "FROM tratamiento t JOIN " + "consulta_veterinaria c ON "
                + "c.id=t.consulta_id JOIN " + "mascota m ON "
                + "m.id=c.mascota_id ORDER BY " + "t.inicio DESC"), new
                LecturaSql("Presupuestos guardados", Set.of(Rol.ADMINISTRADOR,
                Rol.RECEPCION), datos, "SELECT p.id,p.fecha,m.nombre AS "
                + "mascota,pr.nombres AS " + "propietario,p.descripcion,p.su"
                + "btotal,p.d" + "escuento,p.total,p.estado,p.mo" + "tivo_anula"
                + "cion FROM presupuesto p JOIN " + "mascota m "
                + "ON m.id=p.mascota_id JOIN " + "propietario pr "
                + "ON pr.id=p.propietario_id " + "ORDER BY p.id " + "DESC"), new
                LecturaSql("Espera", Set.of(Rol.ADMINISTRADOR, Rol.RECEPCION),
                datos, "SELECT e.id,m.nombre AS "
                + "mascota,e.urgente,COALESCE(pl." + "prioridad,"
                + "0) AS prioridad,e.ingreso,e.mo" + "tivo FROM "
                + "solicitud_espera e JOIN " + "mascota m ON "
                + "m.id=e.mascota_id LEFT JOIN " + "membresia me "
                + "ON me.propietario_id=m.propiet" + "ario_id "
                + "AND CURRENT_DATE BETWEEN " + "me.inicio AND "
                + "me.vencimiento LEFT JOIN " + "plan_membresia "
                + "pl ON pl.id=me.plan_id WHERE "
                + "e.estado='PENDIENTE' ORDER BY " + "e.urgente "
                + "DESC,COALESCE(pl.prioridad,0) " + "DESC,e.ingreso,e.id"), new
                LecturaSql("Proximas dosis", Set.of(Rol.ADMINISTRADOR, Rol
                .VETERINARIO), datos, "SELECT r.id,m.nombre AS "
                + "mascota,p.nombres AS " + "propietario,p.telefono,p.corre"
                + "o,'VACUNA' " + "AS tipo,v.nombre AS "
                + "producto,r.proxima_dosis,CASE WHEN "
                + "r.proxima_dosis<CURRENT_DATE THEN "
                + "'VENCIDA' ELSE 'PROXIMA' END " + "AS estado "
                + "FROM registro_vacunacion r " + "JOIN mascota "
                + "m ON m.id=r.mascota_id JOIN " + "propietario "
                + "p ON p.id=m.propietario_id " + "JOIN vacuna v "
                + "ON v.id=r.vacuna_id WHERE "
                + "r.proxima_dosis<=DATEADD('DAY'" + ",30,CURREN"
                + "T_DATE) UNION ALL SELECT " + "d.id,m.nombre,p.nombres,p.tele"
                + "fono,p.cor" + "reo,'DESPARASITACION',d.produc"
                + "to,d.proxi" + "ma_dosis,CASE WHEN "
                + "d.proxima_dosis<CURRENT_DATE THEN "
                + "'VENCIDA' ELSE 'PROXIMA' END FROM "
                + "desparasitacion d JOIN mascota " + "m ON "
                + "m.id=d.mascota_id JOIN " + "propietario p ON "
                + "p.id=m.propietario_id WHERE "
                + "d.proxima_dosis<=DATEADD('DAY'" + ",30,CURREN"
                + "T_DATE) ORDER BY proxima_dosis"), new
                LecturaSql("Medicamentos", Set.of(Rol.ADMINISTRADOR, Rol
                .VETERINARIO), datos, "SELECT id,nombre,presentacion,"
                + "concentrac" + "ion FROM medicamento ORDER BY " + "nombre"),
                new LecturaSql("Recetas", Set.of(Rol.ADMINISTRADOR, Rol
                .VETERINARIO), datos, "SELECT r.id,c.id AS "
                + "consulta,m.nombre AS " + "mascota,r.fecha,r.observacione"
                + "s FROM " + "receta r JOIN " + "consulta_veterinaria c ON "
                + "c.id=r.consulta_id JOIN " + "mascota m ON "
                + "m.id=c.mascota_id ORDER BY " + "r.id DESC"), new
                LecturaSql("Detalle recetas", Set.of(Rol.ADMINISTRADOR, Rol
                .VETERINARIO), datos, "SELECT d.id,d.receta_id,me.nom"
                + "bre AS " + "medicamento,d.dosis,d.frecuenc" + "ia,d.durac"
                + "ion FROM detalle_receta d JOIN " + "medicamento me ON "
                + "me.id=d.medicamento_id " + "ORDER BY d.receta_id DESC,d.id"),
                new LecturaSql("Signos vitales", Set.of(Rol.ADMINISTRADOR, Rol
                .VETERINARIO), datos, "SELECT s.id,s.consulta_id,m.no"
                + "mbre AS " + "mascota,s.peso,s.temperatura,s" + ".frecuenci"
                + "a_cardiaca FROM signo_vital s JOIN "
                + "consulta_veterinaria c ON " + "c.id=s.consulta_id JOIN "
                + "mascota m ON " + "m.id=c.mascota_id ORDER BY "
                + "s.id DESC"), new LecturaSql("Desparasitaciones", Set.of(Rol
                .ADMINISTRADOR, Rol.VETERINARIO), datos,
                "SELECT d.id,m.nombre AS " + "mascota,v.nombres AS "
                + "veterinario,d.producto,d.aplic" + "acion,d.pr"
                + "oxima_dosis FROM " + "desparasitacion d JOIN "
                + "mascota m ON m.id=d.mascota_id " + "JOIN "
                + "veterinario v ON " + "v.id=d.veterinario_id "
                + "ORDER BY d.id DESC"), new LecturaSql("Correcciones", Set
                .of(Rol.ADMINISTRADOR, Rol.VETERINARIO), datos,
                "SELECT id,consulta_id,usuario," + "fecha,moti"
                + "vo,nota FROM " + "correccion_clinica ORDER BY " + "id DESC"),
                new LecturaSql("Chips", Set.of(Rol.values()), datos,
                "SELECT c.id,m.nombre AS " + "mascota,c.numero,c.fecha_impla"
                + "ntacion " + "FROM chip_identificacion c " + "JOIN mascota "
                + "m ON m.id=c.mascota_id ORDER " + "BY c.id " + "DESC"), new
                LecturaSql("Historial membresias", Set.of(Rol.ADMINISTRADOR,
                Rol.RECEPCION), datos, "SELECT h.id,p.nombres AS "
                + "propietario,pl.nombre AS " + "plan,h.inicio,h.vencimiento,h."
                + "registrada " + "FROM membresia_historial h JOIN "
                + "propietario p ON " + "p.id=h.propietario_id "
                + "JOIN plan_membresia pl ON "
                + "pl.id=h.plan_id ORDER BY h.id DESC"));
    }

    /**
     *  Ejecuta la operacion de resumen.
     *  @return resultado de la operacion
     * @implSpec Las subclases conservan el contrato del caso de uso.
     */
    public Map<String, Object> resumen() {
        return datos.consultar("SELECT (SELECT COUNT(*) FROM "
                + "mascota) AS " + "mascotas,(SELECT COUNT(*) FROM "
                + "propietario) AS " + "propietarios,(SELECT "
                + "COUNT(*) FROM cita WHERE " + "CAST(fecha AS "
                + "DATE)=CURRENT_DATE AND " + "estado<>'CANCELADA') AS "
                + "citas_hoy,(SELECT COUNT(*) FROM "
                + "membresia WHERE CURRENT_DATE " + "BETWEEN "
                + "inicio AND vencimiento) AS " + "membresias").get(0);
    }
}

