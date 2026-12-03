@echo off
setlocal
cd /d "%~dp0"
if not exist "target\vetcuida-escritorio-1.0.0-ejecutable.jar" (
 echo Falta compilar el proyecto. Abra pom.xml en IntelliJ y ejecute Maven package.
 pause
 exit /b 1
)
java -jar "target\vetcuida-escritorio-1.0.0-ejecutable.jar"
if errorlevel 1 pause
