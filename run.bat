@echo off
echo 🚀 Processador de Consultas SQL
echo ================================

REM Verifica se o Java está instalado
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Java não encontrado. Por favor, instale o Java 11 ou superior.
    pause
    exit /b 1
)

REM Verifica se o Maven está instalado
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ❌ Maven não encontrado. Por favor, instale o Maven 3.6 ou superior.
    pause
    exit /b 1
)

echo ✅ Java e Maven encontrados

REM Compila o projeto
echo 🔨 Compilando o projeto...
mvn clean compile

if %errorlevel% neq 0 (
    echo ❌ Erro na compilação. Verifique os logs acima.
    pause
    exit /b 1
)

echo ✅ Compilação concluída

REM Executa a aplicação
echo 🎯 Executando a aplicação...
echo.
echo A interface gráfica será aberta em alguns segundos...
echo.

mvn exec:java -Dexec.mainClass="com.processador.ui.MainFrame" -q

echo.
echo 👋 Aplicação finalizada. Obrigado por usar o Processador de Consultas SQL!
pause
