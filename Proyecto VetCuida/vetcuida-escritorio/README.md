# Estado actual: pruebas y cobertura (03/12/2026)

173 pruebas aprobadas; cero fallos, errores u omisiones. Checkstyle: 0 infracciones.
Cobertura JaCoCo: lineas 62,84 %; ramas 58,48 %. Arranque aislado verificado.
Consulte PRUEBAS_COBERTURA.md para los cambios, evidencias y comandos.
No se modificaron umbrales, exclusiones ni el informe Word.
El servidor SonarQube debe analizar nuevamente estos cambios; no se afirma Passed.

Los apartados siguientes conservan antecedentes de entregas anteriores;
sus cantidades y pendientes no representan el estado actual descrito arriba.

---

# Correcciones para SonarQube

Se aplicaron cambios a los 13 hallazgos del primer analisis.
107 pruebas aprobadas y Checkstyle en cero. Ver REPORTE_CORRECCIONES_SONAR.md.
El nuevo resultado de SonarQube requiere repetir el analisis con su token.
La carpeta local ya esta actualizada. Los reportes siguientes son antecedentes.

# Checkstyle corregido

11 550 infracciones originales → 0, con sun_checks.xml y Checkstyle 9.3.
Las 102 pruebas pasan. Ver REPORTE_CHECKSTYLE.md y la carpeta calidad.
`mvn clean verify` ejecuta pruebas y Checkstyle; `mvn checkstyle:checkstyle`
genera target/reports/checkstyle.html. La carpeta local ya esta actualizada.

# Mejoras de calidad: puntos 1 a 5

Ver REPORTE_MEJORAS_1_5.md para los cambios, pruebas y pendientes.
Checkstyle esta verificado; SonarQube/SonarCloud sigue pendiente.

# VetCuida Escritorio 1.0.0

## Integracion del dominio: 3 de diciembre de 2026

Las 27 entidades participan en operaciones persistentes. Se agregan Diagnosticos
(en Atencion clinica) y Seguimientos manuales (en Prevencion). Ver DOMINIO_INTEGRADO.txt
para uso, arquitectura y limites. El esquema H2 y los registros anteriores se conservan.
El informe Word y sus cantidades deben actualizarse con estos nuevos modulos.


## Revision del 3 de diciembre de 2026

Presupuestos tiene un panel independiente, resultado central y acciones accesibles
al restaurar la ventana. Documentos y formularios generales disponen de scroll.
Las tarifas y la duracion del turno se comparten mediante el Singleton inmutable
ConfiguracionVetCuida y el recurso vetcuida.properties. Para incorporar cambios
en ese recurso al JAR debe recompilar y reiniciar; no hay recarga en caliente.

Ver REVISION_INTERFAZ_Y_PLAN.txt para los cambios, las 93 pruebas aprobadas y las
propuestas estructurales pendientes. El informe Word anterior no se modifica en
esta revision; no se han ejecutado aun los dos analizadores estaticos exigidos.


Sistema de escritorio para la gestion de atencion veterinaria y seguimiento preventivo de mascotas en una clinica. Java 17, Swing, Spring Boot 3.3.5 sin servidor web, JDBC, H2 en archivo y Lombok. Este paquete cierra el alcance funcional acordado para la aplicacion academica; la documentacion formal del curso se prepara despues.

## Abrir y ejecutar

1. Cierre cualquier version anterior de VetCuida.
2. Abra `pom.xml` en IntelliJ como Maven con JDK 17 o 21. Habilite el procesamiento de anotaciones si IntelliJ lo solicita.
3. Ejecute `com.vetcuida.VetCuidaApplication`, o utilice `Iniciar-VetCuida.cmd` con Java instalado.
4. Desde terminal: `mvn test package`, luego `java -jar target/vetcuida-escritorio-1.0.0-ejecutable.jar`.

El ejecutable contiene sus dependencias; no incluye el runtime Java ni necesita PostgreSQL. Para resolver dependencias al compilar por primera vez se requiere acceso a Maven Central. El uso del JAR ya empaquetado es local y no necesita Internet.

## Acceso inicial y datos existentes

El modo normal crea solamente `admin` si la base esta vacia. En la primera
ejecucion aparece un dialogo para establecer su clave temporal (8 a 128 caracteres).
Tambien se puede proporcionar `VETCUIDA_ADMIN_CLAVE_INICIAL` antes del arranque;
retire esa variable tras crear la cuenta. No escriba claves personales en el codigo.
En modo sin interfaz, esa variable es necesaria para una base vacia.

Al ingresar, el administrador debe cambiar la clave temporal. Los usuarios nuevos
tienen la misma obligacion. La migracion 005 exige una renovacion a las cuentas
existentes una vez; conserva sus claves actuales y todos sus registros.
Durante ese paso solo se permite cambiar la clave o cerrar sesion.
El administrador crea las cuentas de recepcion y veterinarios desde Usuarios.

Para una demostracion con una base NUEVA y separada, puede activar expresamente
`VETCUIDA_DEMO=true`. Solo ese modo crea admin, recepcion y veterinario con
`VetCuida2026!`; estas tres cuentas de ejemplo no requieren renovacion inicial.
Nunca sustituye claves de cuentas existentes. Las cuentas nuevas creadas desde
Usuarios si requieren cambio, incluso durante una demostracion.
Se mantiene PBKDF2 con sal aleatoria y 120000 iteraciones.

H2 conserva la informacion en `${user.home}/VetCuida/datos/vetcuida.mv.db` (en el equipo de David normalmente `C:/Users/David/VetCuida/datos`). La ruta no esta dentro del proyecto. La version nueva utiliza la misma base y aplica las migraciones 003/004/005 de manera idempotente, sin eliminar los registros.
Puede configurar `VETCUIDA_DB_URL` y `VETCUIDA_DB_PASSWORD`. No abra simultaneamente dos versiones sobre el mismo archivo H2. Antes de actualizar, puede respaldar la carpeta de datos con el programa cerrado; tambien puede generar un respaldo SQL desde la aplicacion.

## Navegacion

Inicio permanece como acceso directo. Cinco grupos desplegables, uno abierto a la vez, con opciones segun el rol:

| Grupo | Opciones |
|---|---|
| Pacientes | Propietarios, Mascotas e identificacion opcional |
| Atencion clinica | Agenda, Espera, Consultas, Signos vitales, Tratamientos, Recetas, Medicamentos, Correcciones, Diagnosticos |
| Prevencion | Vacunaciones, Desparasitaciones, Proximas dosis, Seguimientos |
| Membresias y servicios | Membresias, Historial de renovaciones, Presupuestos y presupuestos guardados |
| Administracion y documentos | Documentos, Usuarios y catalogos, Respaldos |

El centro del menu tiene desplazamiento vertical; Cambiar mi clave y Cerrar sesion permanecen fijos. La opcion seleccionada se resalta. Los paneles se actualizan sin crear multiples ventanas de modulos. Los formularios breves son dialogos y se ajustan al espacio disponible de pantalla.

## Funciones cerradas en este alcance

- Propietarios: alta, edicion, DNI unico, telefono, correo, domicilio y distrito. Contactos opcionales cuando se desconocen.
- Mascotas: alta, edicion, fichas, especie (Otro requiere detalle), raza, nacimiento exacto/estimado, edad cronologica, sexo, peso, color, esterilizacion confirmada, alergias y observaciones. La edad no asigna etapas clinicas universales.
- Fechas: escritura manual AAAA-MM-DD y calendario de mes/ano/dia. Citas con hora y minutos. Alt + Flecha abajo abre el calendario; puede limpiar o cancelar sin sobrescribir el texto.
- Chip opcional dentro de Mascotas: numero de 15 digitos ingresado manualmente, fecha de implantacion opcional, deteccion de duplicados, busqueda exacta y filtro de tabla. No se integra un lector, GPS ni un registro externo. Las mascotas sin chip funcionan normalmente.
- Agenda: programacion, confirmacion, cancelacion y reprogramacion. Turnos de 30 minutos con control transaccional de cruces de veterinario/paciente. Reprogramar exige confirmar otra vez. Atender registra consulta y estado juntos.
- Atencion: consulta directa o vinculada a cita, historial protegido por rol, diagnostico e indicaciones, borrador con puntos de restauracion, signos vitales y tratamientos por consulta.
- Recetas: multiples medicamentos con dosis, frecuencia y duracion indicadas por el veterinario. Primero Agregar medicamento, luego Guardar receta. No genera dosis automaticamente.
- Prevencion: vacunas por especie, lote y proxima dosis, desparasitaciones, seguimiento combinado de dosis vencidas y proximas en 30 dias, con datos de contacto.
- Correcciones: notas con motivo, autor y fecha anexadas al historial; el texto clinico original no se sobrescribe.
- Membresias: asignacion, renovacion, vigencia, descuento y conservacion de periodos anteriores.
- Espera: urgencia clinica primero, luego prioridad de membresia vigente y finalmente orden de llegada. No desplaza citas existentes ni decide automaticamente si un caso es urgente.
- Presupuestos: prestaciones por Decorator, descuento vigente, guardado atomico de cabecera y detalle, consulta de servicios y anulacion con motivo conservando los datos.
- Administracion: cuentas, roles, activacion/desactivacion, cambio de clave, vacunas y planes editables, datos de clinica (nombre, RUC opcional, direccion), perfiles veterinarios y especialidades.
- Documentos: ficha y constancia con datos de clinica/paciente, vista previa, TXT/HTML e impresion mediante dialogo del sistema. PDF se obtiene mediante una impresora PDF instalada; no hay generador PDF independiente.
- Respaldos: exportacion SQL desde Administracion o Respaldos, sin cerrar el programa. No sobrescribe archivos previos. La recuperacion se realiza en una base nueva mediante RUNSCRIPT; no se incluye una accion que reemplace la base en uso.

Los presupuestos guardados conservan importes; modificar un plan cambia beneficios vigentes, no los totales de presupuestos anteriores. El registro del chip es complementario y opcional. Los roles se verifican en servicios, ademas de ocultar opciones en las vistas.

## Arquitectura

Las pantallas llaman interfaces por modulo: PacientesService, IdentificacionService, AgendaService, ConsultaService, VacunacionService, MembresiasService, PresupuestosService, EsperaService, TratamientosService, RecetasService, SignosService, DesparasitacionService, NotasClinicasService, UsuariosService, CatalogosService, ClinicaConfiguracionService y ProfesionalesService.
ConsultaDatos autoriza lecturas y usa un catalogo extensible de LecturaModulo. SQL de lectura esta en CatalogoLecturasJdbc. Pacientes e identificacion tienen repositorios tipados. DatosRepositoryJdbc implementa parametros preparados y transacciones por hilo con commit/rollback. No se comparte una conexion global entre hilos.
Las antiguas interfaces agregadas y sus adaptadores viven exclusivamente en src/test para conservar las pruebas historicas; no se distribuyen en el JAR de produccion. DTO Cotizacion y LineaReceta tienen contratos independientes.
PublicadorEventos separa servicios del mecanismo de suscripcion de Observer. El Proxy recibe HistorialClinico y es la implementacion primaria inyectada a los consumidores. PanelFactory compone las vistas; no contiene reglas del negocio y no se cuenta como evidencia del patron Factory Method.
Lombok genera acceso y constructores simples; las validaciones siguen explicitas. No se usa @Data indiscriminadamente. Los modelos identifican referencias con IDs y los servicios coordinan sus invariantes.

## Verificacion y limites

Ejecute `mvn test`. JaCoCo genera `target/site/jacoco/index.html` y JUnit guarda resultados en `target/surefire-reports`.
Se prueban reglas, roles, migraciones conservadoras, persistencia, rollback, solicitudes concurrentes, menu pequeno, seleccion de calendario, contratos sustituibles, extensibilidad y un recorrido integral entre roles con respaldo recuperado en otra base. La prueba de pantallas carga y renderiza 14 paneles fuera de pantalla; no equivale a probar manualmente cada dialogo nativo de impresion o todos los dispositivos.
Verificacion de arranque sin mostrar ventanas: `java -jar target/vetcuida-escritorio-1.0.0-ejecutable.jar --verificar`.
Los mapas de lecturas son proyecciones para tablas; los repositorios tipados se utilizan en pacientes e identificacion. La cobertura mide el codigo ejecutado y no demuestra por si sola correccion o cumplimiento total de SOLID.

Se mantienen 27 entidades de negocio y 27 tablas de negocio mas schema_version tecnica. La tabla por si sola no prueba una funcionalidad: el recorrido de cierre verifica las operaciones principales.

UML, tablas explicativas e informe formal siguen pendientes por decision del usuario. SonarQube/PMD/Checkstyle no se han ejecutado en este entorno; no se presentan los tests de arquitectura como sustitutos de esas herramientas. Se incluyen evidencias locales de diseno y pruebas para su revision. La aplicacion no incluye SaaS, web, cobros electronicos, correo automatico, escaneo de chip o MongoDB.
