@echo off
cd /d "%~dp0"
echo Compilando FrecuenciaCero.java...
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out FrecuenciaCero.java
if errorlevel 1 goto error
jar cfe FrecuenciaCero.jar FrecuenciaCero -C out .
if errorlevel 1 goto error
echo Listo: FrecuenciaCero.jar
pause
exit /b 0

:error
echo Ocurrio un error al compilar. Verifique que el JDK este instalado.
pause
exit /b 1
