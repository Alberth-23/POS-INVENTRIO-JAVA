#!/bin/bash

# 1. Crear carpetas necesarias
mkdir -p lib
mkdir -p out

# 2. Descargar el driver de PostgreSQL si no existe
DRIVER_VERSION="42.7.3"
DRIVER_JAR="postgresql-${DRIVER_VERSION}.jar"

if [ ! -f "lib/${DRIVER_JAR}" ]; then
    echo "⬇️ Descargando PostgreSQL JDBC Driver..."
    curl -s -L -o lib/${DRIVER_JAR} "https://repo1.maven.org/maven2/org/postgresql/postgresql/${DRIVER_VERSION}/${DRIVER_JAR}"
    echo "✅ Driver descargado."
fi

# 2.1 Descargar JFreeChart
JF_VERSION="1.5.3"
JF_JAR="jfreechart-${JF_VERSION}.jar"
if [ ! -f "lib/${JF_JAR}" ]; then
    echo "⬇️ Descargando JFreeChart..."
    curl -s -L -o lib/${JF_JAR} "https://repo1.maven.org/maven2/org/jfree/jfreechart/${JF_VERSION}/${JF_JAR}"
    echo "✅ JFreeChart descargado."
fi

# 2.2 Descargar OpenPDF (Para boletas/facturas)
PDF_VERSION="1.3.30"
PDF_JAR="openpdf-${PDF_VERSION}.jar"
if [ ! -f "lib/${PDF_JAR}" ]; then
    echo "⬇️ Descargando OpenPDF..."
    curl -s -L -o lib/${PDF_JAR} "https://repo1.maven.org/maven2/com/github/librepdf/openpdf/${PDF_VERSION}/${PDF_JAR}"
    echo "✅ OpenPDF descargado."
fi

# 2.3 Descargar FlatLaf (Look and Feel)
FLATLAF_VERSION="3.4"
FLATLAF_JAR="flatlaf-${FLATLAF_VERSION}.jar"
if [ ! -f "lib/${FLATLAF_JAR}" ]; then
    echo "⬇️ Descargando FlatLaf..."
    curl -s -L -o lib/${FLATLAF_JAR} "https://repo1.maven.org/maven2/com/formdev/flatlaf/${FLATLAF_VERSION}/${FLATLAF_JAR}"
    echo "✅ FlatLaf descargado."
fi

# 2.4 Descargar ZXing (Para códigos QR)
ZXING_VERSION="3.5.2"
ZXING_CORE="zxing-core-${ZXING_VERSION}.jar"
ZXING_JAVASE="zxing-javase-${ZXING_VERSION}.jar"
if [ ! -f "lib/${ZXING_CORE}" ]; then
    echo "⬇️ Descargando ZXing Core..."
    curl -s -L -o lib/${ZXING_CORE} "https://repo1.maven.org/maven2/com/google/zxing/core/${ZXING_VERSION}/core-${ZXING_VERSION}.jar"
    echo "✅ ZXing Core descargado."
fi
if [ ! -f "lib/${ZXING_JAVASE}" ]; then
    echo "⬇️ Descargando ZXing JavaSE..."
    curl -s -L -o lib/${ZXING_JAVASE} "https://repo1.maven.org/maven2/com/google/zxing/javase/${ZXING_VERSION}/javase-${ZXING_VERSION}.jar"
    echo "✅ ZXing JavaSE descargado."
fi

# 3. Compilar el código Java
echo "⚙️ Compilando código..."
find src -name "*.java" > sources.txt
javac -d out -cp "lib/*" @sources.txt
cp -r src/resources out/ 2>/dev/null || true
COMPILATION_STATUS=$?
rm sources.txt

if [ $COMPILATION_STATUS -ne 0 ]; then
    echo "❌ Error de compilación."
    exit 1
fi

# 4. Ejecutar la aplicación
echo "🚀 Ejecutando Sistema POS..."
java -cp "out:lib/*" com.pos.Main
