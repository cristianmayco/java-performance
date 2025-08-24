#!/bin/bash

echo "=== Java Performance Benchmarks ==="
echo "Executando testes de performance com JMH..."
echo ""

# Compile o projeto
echo "Compilando o projeto..."
mvn clean compile
if [ $? -ne 0 ]; then
    echo "Erro na compilação!"
    exit 1
fi

echo ""
echo "Escolha qual benchmark executar:"
echo "1. String Concatenation (StringBuilder vs concatenação)"
echo "2. List Performance (ArrayList vs LinkedList)"
echo "3. Boxing/Unboxing"
echo "4. Loop vs Stream"
echo "5. Array Optimizations"
echo "6. Executar todos os benchmarks"
echo ""

read -p "Digite sua escolha (1-6): " choice

case $choice in
    1)
        echo "Executando StringConcatenationBenchmark..."
        mvn exec:java -Dexec.args="com.example.performance.StringConcatenationBenchmark"
        ;;
    2)
        echo "Executando ListPerformanceBenchmark..."
        mvn exec:java -Dexec.args="com.example.performance.ListPerformanceBenchmark"
        ;;
    3)
        echo "Executando BoxingUnboxingBenchmark..."
        mvn exec:java -Dexec.args="com.example.performance.BoxingUnboxingBenchmark"
        ;;
    4)
        echo "Executando LoopVsStreamBenchmark..."
        mvn exec:java -Dexec.args="com.example.performance.LoopVsStreamBenchmark"
        ;;
    5)
        echo "Executando ArrayOptimizationBenchmark..."
        mvn exec:java -Dexec.args="com.example.performance.ArrayOptimizationBenchmark"
        ;;
    6)
        echo "Executando todos os benchmarks..."
        echo ""
        echo "=== StringConcatenationBenchmark ==="
        mvn exec:java -Dexec.args="com.example.performance.StringConcatenationBenchmark"
        echo ""
        echo "=== ListPerformanceBenchmark ==="
        mvn exec:java -Dexec.args="com.example.performance.ListPerformanceBenchmark"
        echo ""
        echo "=== BoxingUnboxingBenchmark ==="
        mvn exec:java -Dexec.args="com.example.performance.BoxingUnboxingBenchmark"
        echo ""
        echo "=== LoopVsStreamBenchmark ==="
        mvn exec:java -Dexec.args="com.example.performance.LoopVsStreamBenchmark"
        echo ""
        echo "=== ArrayOptimizationBenchmark ==="
        mvn exec:java -Dexec.args="com.example.performance.ArrayOptimizationBenchmark"
        ;;
    *)
        echo "Opção inválida!"
        exit 1
        ;;
esac

echo ""
echo "Benchmark concluído!"