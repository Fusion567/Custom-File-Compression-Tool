@echo off
REM ============================================================
REM  Huffman Compression Tool - Test Runner
REM  Requires: JDK 17+ on PATH, JUnit 5 jars in lib\ folder
REM  For easy testing, use Maven: mvn test
REM ============================================================

echo.
echo  Running with Maven...
echo  =========================================

mvn test -q

if %ERRORLEVEL% neq 0 (
    echo  [ERROR] Some tests failed!
    exit /b 1
)

echo.
echo  All tests passed!
echo.
