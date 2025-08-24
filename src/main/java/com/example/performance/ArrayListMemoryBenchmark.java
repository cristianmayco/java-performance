package com.example.performance;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class ArrayListMemoryBenchmark {

    @Param({"50", "200", "1000", "5000"})
    private int databaseResultSize;

    @Benchmark
    public List<String> simulateDatabaseWithoutCapacity() {
        // Simula buscar dados do banco sem definir capacidade
        List<String> results = new ArrayList<>();
        
        for (int i = 0; i < databaseResultSize; i++) {
            results.add("registro_" + i + "_dados_importantes");
        }
        
        return results;
    }

    @Benchmark
    public List<String> simulateDatabaseWithCapacity() {
        // Simula buscar dados do banco definindo capacidade
        List<String> results = new ArrayList<>(databaseResultSize);
        
        for (int i = 0; i < databaseResultSize; i++) {
            results.add("registro_" + i + "_dados_importantes");
        }
        
        return results;
    }

    @Benchmark
    public List<String> simulateDatabaseWithOverestimatedCapacity() {
        // Simula definir capacidade maior que necessário (comum na prática)
        List<String> results = new ArrayList<>(databaseResultSize * 2);
        
        for (int i = 0; i < databaseResultSize; i++) {
            results.add("registro_" + i + "_dados_importantes");
        }
        
        return results;
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(ArrayListMemoryBenchmark.class.getSimpleName())
                .build();

        new Runner(opt).run();
    }
}