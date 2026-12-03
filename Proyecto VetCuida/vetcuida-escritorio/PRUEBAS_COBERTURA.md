# Verificacion de pruebas y cobertura - 3 de diciembre de 2026

Se agregaron cinco clases de prueba (66 casos), sin cambios en codigo de
produccion, reglas de Checkstyle, umbrales de SonarQube ni exclusiones de cobertura.
El informe Word no se modifica en esta revision.

| Evidencia | Antes | Despues |
| --- | ---: | ---: |
| Pruebas JUnit | 107 | 173 |
| Fallos / errores / omitidas | 0 / 0 / 0 | 0 / 0 / 0 |
| Lineas cubiertas JaCoCo | 2447 / 4317 | 2713 / 4317 |
| Cobertura de lineas | 56,68 % | 62,84 % |
| Ramas cubiertas JaCoCo | 493 / 1026 | 600 / 1026 |
| Cobertura de ramas | 48,05 % | 58,48 % |
| Infracciones Checkstyle | 0 | 0 |

Casos agregados:

- ValidacionLimitesTest: texto requerido/opcional, normalizacion y limites de claves.
- TransaccionesAisladasTest: commit y rollback anidados, fallo SQL, recuperacion y parametros preparados.
- ReglasAdicionalesTest: rangos y duplicados de planes, fechas y acciones invalidas de agenda,
  conflicto de actualizacion, permisos, referencias profesionales y aislamiento de observadores.
- VistasAsincronasTest: seis listados por tres roles, filtros literales, formatos documentales,
  conversion de campos, trabajo fuera del EDT, resultados en el EDT y descarte de respuestas antiguas.
- SeguimientoVistaIntegracionTest: carga de diagnosticos desde H2, actualizacion y atencion del
  registro correcto despues de ordenar una tabla.

Todas las pruebas usan bases H2 en memoria. El arranque del JAR se comprobo
con --verificar, URL H2 de memoria y demostracion explicita. No se uso la base personal.
El aviso de Observer en el log corresponde al fallo simulado deliberadamente para
comprobar que una vista defectuosa no impide notificar al siguiente observador.

Se ejecuto clean verify y luego se genero el reporte HTML de Checkstyle.
JaCoCo: target/site/jacoco/index.html; XML: target/site/jacoco/jacoco.xml.
JUnit: target/surefire-reports. Checkstyle: target/reports/checkstyle.html.

El 62,84 % es cobertura GLOBAL DE LINEAS JaCoCo, no un nuevo resultado del servidor.
SonarQube combina lineas y condiciones y calcula codigo nuevo segun su periodo.
No se afirma Passed ni una nueva cantidad de incidencias hasta publicar otro analisis.
Los JSON sonarqube-*-final.json conservan el analisis previo, no estas nuevas pruebas.
La cobertura continua por debajo del 80 %. El codigo pendiente se concentra en
dialogos, ventanas, exportacion e impresion de la interfaz; no se excluyeron estas clases.
Las pruebas de componentes fuera de pantalla no sustituyen la comprobacion manual
de dialogos nativos, impresoras ni una aceptacion completa por un usuario.

Desde PowerShell en la carpeta del proyecto, utilizando la variable $mvn que
apunta a mvn.cmd:

```powershell
& $mvn clean verify
& $mvn org.apache.maven.plugins:maven-checkstyle-plugin:3.6.0:checkstyle
& $mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar "-Dsonar.projectKey=vetcuida" "-Dsonar.host.url=http://localhost:9000"
```

Para el ultimo comando debe estar encendido SonarQube y existir SONAR_TOKEN en
la misma sesion de PowerShell. El token no se incluye en archivos ni comandos.
El informe XML de JaCoCo debe provenir del verify recien terminado.
