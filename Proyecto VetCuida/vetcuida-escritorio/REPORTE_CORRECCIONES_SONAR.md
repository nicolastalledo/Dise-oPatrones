# Correcciones de los hallazgos de SonarQube en VetCuida

Fecha: 3 de diciembre de 2026.

## Estado de esta entrega

El reporte original contiene 13 hallazgos: 2 Blocker de mantenibilidad,
1 High y 9 Medium de fiabilidad, y 1 Low de seguridad. Se aplicaron cambios
para las seis reglas involucradas, sin excluir archivos ni desactivar reglas.

| Regla | Cantidad original | Cambio aplicado |
|---|---:|---|
| S1845 | 1 Blocker | FORMATO_FECHA distingue el formateador del metodo fecha(). |
| S2699 | 1 Blocker | La prueba del render comprueba dimensiones, contenido no uniforme y persistencia del PNG. |
| S2119 | 1 High | Una instancia SecureRandom reutilizada genera bytes nuevos para cada sal. |
| S2142 | 7 Medium | Los trabajadores Swing capturan la interrupcion por separado y restauran su estado. Se conservan las acciones de recuperacion de controles. |
| S8786 | 2 Medium | Correo y detector de SQL de arquitectura usan recorridos sin las expresiones con retroceso reportadas. |
| S4507 | 1 Low | El fallo de arranque se registra con SLF4J; se retira printStackTrace(). |

Estos son cambios aplicados al codigo, no un resultado nuevo del servidor.
Se debe repetir el analisis para confirmar cuantos hallazgos se cierran y si
aparece algun otro. No se afirma que SonarQube ya muestre cero incidencias.

## Validacion realizada

- 107 pruebas JUnit aprobadas: 0 fallos, 0 errores y 0 omitidas.
- Las 102 pruebas anteriores se conservan. Se agregaron 5: cuatro de claves y
  correo, y una para asegurar que el detector de arquitectura reconoce las
  cuatro operaciones SQL que comprobaba antes.
- La prueba existente de render se fortalecio con aserciones reales.
- Checkstyle 9.3 con sun_checks.xml: 0 infracciones, sin cambiar sus reglas.
- Maven verify termino con BUILD SUCCESS.
- El JAR confirmo VERIFICACION_OK con H2 en memoria y modo demostracion.

## Comportamiento preservado

Se mantiene PBKDF2, el numero de iteraciones, el tamano de la sal y el formato
de los hashes. No se reemplaza SecureRandom por un generador no criptografico.
Las claves anteriores siguen siendo validas y sus pruebas de autenticacion
permanecen aprobadas.

El correo sigue siendo opcional. Si se ingresa, se comprueba una estructura
basica con un solo arroba, usuario, dominio, punto y ausencia de espacios.
No se comprueba la existencia del buzon. El servicio conserva el limite de
longitud y valida antes de escribir en H2. Se probaron direcciones habituales,
entradas invalidas, entradas largas, edicion y eliminacion del correo opcional.

No se modifica el esquema H2 ni las 27 entidades del dominio. Las pruebas usan
bases de memoria independientes; no se abrio la base personal del usuario.
Se mantienen los patrones y sus contratos; el cambio del calendario renombra
el formateador y conserva el metodo fecha().

## Como confirmar el resultado en SonarQube

Desde la misma terminal que ya tiene configurada la variable $mvn, solicite
el token sin escribirlo en el codigo ni compartirlo:

```powershell
$env:SONAR_TOKEN = (Read-Host 'Pega tu token de SonarQube').Trim()
```

Ejecute esta instruccion completa en una sola linea:

```powershell
& $mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar "-Dsonar.projectKey=vetcuida" "-Dsonar.projectName=vetcuida" "-Dsonar.host.url=http://localhost:9000" "-Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml"
```

El proyecto ya esta compilado y sus pruebas ejecutadas. Si se cambia el codigo
de nuevo, ejecute primero `& $mvn clean verify`.

Cuando termine, revise el proyecto en localhost:9000 y exporte de nuevo
`/api/issues/search?componentKeys=vetcuida&ps=100` desde su navegador autenticado.
Guarde ese nuevo resultado como sonarqube-issues.json para comparar con el
reporte original que se conserva en calidad/sonarqube-antes.json.

Al terminar puede quitar el token de la terminal:

```powershell
Remove-Item Env:SONAR_TOKEN
```

## Evidencia incluida

- calidad/sonarqube-antes.json: los 13 hallazgos originales.
- calidad/seguimiento-sonar.csv: regla, archivo y correccion de cada hallazgo.
- calidad/verificacion-correcciones-sonar.log: pruebas y Checkstyle.
- calidad/arranque-correcciones-sonar.log: comprobacion del ejecutable.
- calidad/checkstyle-tras-sonar.xml: resultado de estilo actualizado.
- target/reports/checkstyle.html: reporte visual actual de Checkstyle.
- target/surefire-reports y target/site/jacoco: pruebas y cobertura.

La cobertura, la duplicacion y el Quality Gate se deben consultar otra vez en
el servidor. El aumento de pruebas no implica por si solo un porcentaje de
cobertura determinado. No se modifico el informe Word ni se marcaron hallazgos
como resueltos de manera manual en SonarQube.
