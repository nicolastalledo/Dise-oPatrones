# Revision tecnica del diseno de VetCuida

Esta lista identifica decisiones verificables del programa. No es el informe formal del curso ni una certificacion universal de cumplimiento; debe contrastarse con las pruebas y el codigo.

## SOLID

| Principio | Evidencia en produccion | Verificacion |
|---|---|---|
| SRP | Servicios separados para agenda, consulta, prevencion, presupuesto, membresia, receta, usuarios y catalogos; vistas sin SQL | ArquitecturaTest y recorrido integral |
| OCP | LecturaModulo admite nuevas lecturas sin editar ConsultaDatosImpl; documentos y prestaciones aceptan implementaciones nuevas | lecturaExtensible, sustituirDocumentos y sustituirPrestacion |
| LSP | Creadores/representaciones compatibles y prestaciones sustituibles respetan sus contratos; real y Proxy devuelven el mismo historial bajo acceso autorizado | pruebas de contratos y Proxy |
| ISP | Command depende solo de AgendaService; las vistas de consulta reciben ConsultaDatos; interfaces agregadas antiguas solo en pruebas | comando y sinFachadas |
| DIP | Repositorios, servicios, historial y publicacion de eventos se reciben por interfaces y constructor | proxy, eventos e inspeccion de constructores |

## Nueve patrones acordados

| Patron | Participantes y aplicacion | Evidencia |
|---|---|---|
| Singleton | ConfiguracionVetCuida con Holder e instancia inmutable | Identidad compartida, tarifas de presupuestos y duracion de turnos |
| Factory Method | CreadorDocumento, CreadorFicha y CreadorConstancia; metodo crear devuelve Documento | Exportacion y contratos de creadores |
| Decorator | Prestacion, ConsultaBase, PrestacionAdicional, ConAnalisis, ConCuracion | Cotizacion, composicion y precision monetaria |
| Proxy | HistorialClinico, HistorialReal, HistorialProtegido | Permiso por rol antes de delegar |
| Bridge | Documento y Representacion; fichas/constancias independientes de Texto/Html | Combinaciones de documentos y formatos |
| State | EstadoDeCita y estados Programada, Confirmada, Atendida, Cancelada | Operaciones validas y transiciones invalidas |
| Observer | EventosClinica, observadores y puerto PublicadorEventos | Publicacion tras persistir y cancelacion de suscripcion |
| Command | Comando, CambiarCita, Invocador y AgendaService receptor | Botones de confirmar/cancelar y pruebas de estados |
| Memento | BorradorConsulta, Instantanea opaca e HistorialBorrador | Restauracion LIFO antes de guardar consulta |

PanelFactory es un punto de composicion de vistas y no reemplaza la demostracion de Factory Method. El enum EstadoCita por si solo tampoco se presenta como State. CommandLineRunner no se usa como evidencia de Command.

## Alcance de la comprobacion

Las pruebas incluyen persistencia H2 en archivo, migracion de esquema previo, transacciones con rollback, bloqueo de turnos simultaneos, seguridad por rol, perdida de permisos al cerrar sesion, menu con scroll y pie fijo, seleccion de calendario y recorrido por roles con restauracion del respaldo SQL.
El informe de cobertura se adjunta como resultado de JaCoCo. No se inventan porcentajes ni resultados de analizadores no ejecutados. La inspeccion por codigo y las pruebas no equivalen a una validacion manual exhaustiva de cada pantalla ni a garantizar que nunca aparecera un defecto.
