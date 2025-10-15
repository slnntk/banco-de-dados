#!/bin/bash

# Script para executar o Processador de Consultas SQL

echo "🚀 Processador de Consultas SQL"
echo "================================"

# Verifica se o Java está instalado
if ! command -v java &> /dev/null; then
    echo "❌ Java não encontrado. Por favor, instale o Java 11 ou superior."
    exit 1
fi

# Verifica se o Maven está instalado
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven não encontrado. Por favor, instale o Maven 3.6 ou superior."
    exit 1
fi

echo "✅ Java e Maven encontrados"

# Compila o projeto
echo "🔨 Compilando o projeto..."
mvn clean compile

if [ $? -ne 0 ]; then
    echo "❌ Erro na compilação. Verifique os logs acima."
    exit 1
fi

echo "✅ Compilação concluída"

# Executa a aplicação
echo "🎯 Executando a aplicação..."
echo ""
echo "A interface gráfica será aberta em alguns segundos..."
echo ""

mvn exec:java -Dexec.mainClass="com.processador.ui.MainFrame" -q

echo ""
echo "👋 Aplicação finalizada. Obrigado por usar o Processador de Consultas SQL!"
