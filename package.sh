#!/bin/bash

# Script para generar un Fat JAR (JAR con todas las dependencias incluidas)
echo "📦 Iniciando proceso de empaquetado..."

# 1. Limpiar y preparar
rm -rf out_temp
mkdir -p out_temp
mkdir -p dist

# 2. Compilar código fuente
echo "⚙️ Compilando código..."
find src -name "*.java" > sources.txt
javac --release 8 -d out_temp -cp "lib/*" @sources.txt
if [ $? -ne 0 ]; then
    echo "❌ Error de compilación."
    exit 1
fi
rm sources.txt

# 3. Extraer todas las librerías de /lib en la carpeta temporal
echo "📚 Consolidando librerías..."
for jar in lib/*.jar; do
    unzip -qo "$jar" -d out_temp
done

# Eliminar metadatos de las otras librerías para evitar conflictos
rm -rf out_temp/META-INF/*.SF
rm -rf out_temp/META-INF/*.DSA
rm -rf out_temp/META-INF/*.RSA

# 4. Copiar recursos
echo "🖼️ Copiando recursos..."
cp -r src/resources out_temp/

# 5. Crear el JAR final con el manifiesto
echo "🏗️ Creando archivo JAR final..."
jar cfe dist/POS-Sistema.jar com.pos.Main -C out_temp .

# 6. Limpieza
rm -rf out_temp
echo "✅ Proceso completado con éxito."
echo "🎯 El ejecutable consolidado se encuentra en: dist/POS-Sistema.jar"
echo "---"
echo "Para generar el instalador .EXE en Windows, usa este comando en tu terminal de Windows:"
echo "jpackage --type exe --input dist/ --dest output/ --main-jar POS-Sistema.jar --main-class com.pos.Main --name \"POS-Inventario\" --icon src/resources/logo.ico --win-shortcut --win-menu --vendor \"TuNombreOEmpresa\""
