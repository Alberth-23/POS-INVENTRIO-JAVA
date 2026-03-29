@echo off
echo 📦 Iniciando sistema POS...
echo ------------------------------------------

:: Entrar a la carpeta dist
cd dist

:: Intentar ejecutar el JAR
java -jar POS-Sistema.jar

:: Si hay un error, mantener la ventana abierta para ver el mensaje
if %errorlevel% neq 0 (
    echo.
    echo ❌ El sistema no pudo iniciar correctamente.
    echo ------------------------------------------
    echo Posibles causas:
    echo 1. Java no esta instalado (prueba ejecutar: java -version)
    echo 2. La version de Java es antigua (necesitas Java 21 o superior)
    echo 3. No tienes PostgreSQL instalado y configurado.
    echo.
    pause
)
