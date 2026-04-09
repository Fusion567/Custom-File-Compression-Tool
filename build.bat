@echo off
REM ============================================================
REM  Huffman Compression Tool - Build Script
REM  Requires: JDK 17+ on PATH
REM ============================================================

echo.
echo  Building Huffman Compression Tool...
echo  =========================================

REM Create output directories
if not exist "out\classes" mkdir out\classes

REM Compile all Java sources
echo  [1/2] Compiling sources...
javac -d out\classes ^
  src\main\java\com\huffman\model\HuffmanNode.java ^
  src\main\java\com\huffman\model\LeafNode.java ^
  src\main\java\com\huffman\model\InternalNode.java ^
  src\main\java\com\huffman\model\CompressionResult.java ^
  src\main\java\com\huffman\util\BitWriter.java ^
  src\main\java\com\huffman\util\BitReader.java ^
  src\main\java\com\huffman\util\FileUtils.java ^
  src\main\java\com\huffman\service\FrequencyAnalyzer.java ^
  src\main\java\com\huffman\service\HuffmanTreeBuilder.java ^
  src\main\java\com\huffman\service\HuffmanEncoder.java ^
  src\main\java\com\huffman\service\HuffmanDecoder.java ^
  src\main\java\com\huffman\service\CompressionService.java ^
  src\main\java\com\huffman\ui\ConsoleUI.java ^
  src\main\java\com\huffman\Main.java

if %ERRORLEVEL% neq 0 (
    echo  [ERROR] Compilation failed!
    exit /b 1
)

REM Create JAR
echo  [2/2] Creating JAR...
cd out\classes
jar cfe ..\huffman-tool.jar com.huffman.Main com\
cd ..\..

echo.
echo  Build successful!
echo  Run with: java -jar out\huffman-tool.jar
echo  Or:       java -cp out\classes com.huffman.Main
echo.
