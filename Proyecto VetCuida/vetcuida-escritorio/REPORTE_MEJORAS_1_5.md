# Reporte de mejoras de VetCuida: puntos 1 a 5

Fecha: 3 de diciembre de 2026. Proyecto: aplicacion de escritorio Java/Swing,
Spring Boot y H2. Esta entrega continua la version de 27 entidades integradas.

## Resultado y evidencia

| Punto autorizado | Cambio realizado | Resultado verificable |
|---|---|---|
| 1. Acciones de agenda | AccionCita enum en la interfaz, Command y botones; interpretacion validada para llamadas anteriores con texto. | Se rechazan acciones inexistentes. State sigue decidiendo las transiciones. |
| 2. Validaciones repetidas | Validaciones centraliza textos obligatorios/opcionales, limites y longitud de claves. Pacientes, profesionales y servicios clinicos la reutilizan. | Las reglas de permisos, fechas clinicas, especies y periodos permanecen en sus servicios. |
| 3. Errores y credenciales | ErroresPresentacion distingue reglas de negocio, fechas, numeros y restricciones SQL. Los errores tecnicos inesperados se registran sin mostrar su detalle interno. Se separa demo de inicio normal y se exige cambiar claves temporales. | Pruebas de alta, renovacion, rechazo de la misma clave, permisos bloqueados y preservacion de cuentas antiguas. |
| 4. Ventana principal | PanelAtencion administra tablas/formularios clinicos; PanelDocumentos administra documentos; TareasVista comparte ejecucion asincrona con version de navegacion. | VentanaPrincipal pasa de 638 a 272 lineas fisicas. Conserva navegacion, sesion y composicion de vistas. |
| 5. Lecturas y SQL | Catalogo cerrado de consultas por identificador; sin concatenar nombres de tabla. Agenda tiene parametros explicitos y metodos descriptivos. Autenticacion y configuracion de clinica usan repositorios con objetos tipados. | No se encontraron sentencias SQL literales en el paquete service. Los valores siguen enviados con parametros JDBC. |

## Pruebas realizadas

- Compilacion limpia y empaquetado Maven: clean package, sin descargar dependencias.
- 102 pruebas JUnit aprobadas, 0 fallos, 0 errores y 0 omitidas.
- Incluye las 95 pruebas anteriores y 7 pruebas de las nuevas mejoras.
- Se comprueban flujos clinicos, restricciones, permisos, patrones, presupuestos y adaptacion de componentes Swing.
- Las pruebas usan bases H2 en memoria, independientes de la base real del equipo.
- El ejecutable se comprueba aparte con --verificar y una base de memoria de prueba.
- Evidencias: target/surefire-reports y target/site/jacoco dentro del ZIP.

## Acceso tras actualizar

La migracion 005 agrega cambio_clave. Conserva los datos y los hashes existentes;
las cuentas antiguas deben renovar su clave una vez al ingresar. Use primero su
clave actual y luego establezca una distinta. Las cuentas nuevas tambien deben
cambiar la clave temporal antes de realizar operaciones.

Con una base vacia, el modo normal crea solo admin. Solicita su clave temporal
mediante un dialogo o la variable VETCUIDA_ADMIN_CLAVE_INICIAL. Posteriormente,
el administrador crea recepcionistas y veterinarios desde Usuarios. Retire esa
variable cuando ya exista la cuenta. No hay una clave universal de produccion.

El modo academico requiere activar expresamente VETCUIDA_DEMO=true. Solo si no
existen usuarios crea admin, recepcion y veterinario con VetCuida2026!. Estas
tres cuentas de demostracion se exceptuan del cambio inicial. No sobrescribe
cuentas existentes. Utilicelo con una base nueva y separada para practicar.

No se modifico la base personal durante este trabajo. Al abrir esta version
contra la base habitual se aplicara la migracion. Puede conservar el ZIP anterior;
para volver a una version antigua conviene usar un respaldo previo, sin ejecutar
ambas versiones a la vez sobre el mismo archivo.

## Relacion con SOLID y patrones

- SRP: navegacion, formularios, documentos, validaciones y errores tienen responsabilidades separadas.
- DIP e ISP: autenticacion y configuracion dependen de puertos especificos; agenda expresa parametros de su caso de uso.
- Command conserva la ejecucion de acciones; AccionCita limita las opciones disponibles.
- State conserva las transiciones permitidas de las citas.
- Singleton mantiene tarifas y duracion de turno comunes; no se anadio un Singleton artificial.
- Los patrones Observer, Decorator, Bridge, Proxy, Factory y Memento conservan sus casos de uso; sus pruebas anteriores siguen aprobadas.
- Se mantienen las 27 entidades de dominio. AccionCita, EstadoCita y Rol son enums y no se cuentan como entidades adicionales.

## Limites y siguiente etapa

Los puntos 1 a 5 estan implementados en el alcance descrito. Esto no certifica
que el proyecto carezca de hallazgos altos o medios: sus severidades deben
verificarse con reglas y resultados reproducibles de las herramientas.

Por indicacion del equipo, no se ejecuto ni configuro la etapa 6:
SonarQube/SonarCloud y PMD o Checkstyle.

Se conservan proyecciones List<Map<String,Object>> para tablas de pantalla y
algunos repositorios de otros modulos, y algunos parametros genericos en esos
adaptadores. H2 ejecuta SQL normalmente: esos tipos no significan funciones
pendientes de integrar. La parte tipada de agenda mejora sus parametros; el
mapeo de algunas lecturas todavia se hace dentro del servicio. Una conversion
completa de todas las proyecciones a DTO es una mejora posterior, no se afirma
que haya desaparecido todo uso de Map/Object.

Las pruebas Swing comprueban componentes, no reemplazan una revision visual
completa con la resolucion y escala de Windows del usuario. La separacion de
VentanaPrincipal reduce su responsabilidad pero no constituye una medicion
automatica de complejidad. La cobertura JaCoCo es evidencia adicional, no una
clasificacion de severidad ni una garantia de ausencia de defectos.

No se actualizo el Word ni se cambiaron sus severidades a bajas de forma manual.
Los documentos previos del ZIP son antecedentes; este reporte describe la
entrega actual. Falta cerrar la tabla final de hallazgos con los analizadores.
