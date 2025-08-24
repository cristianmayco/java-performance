package com.example.performance;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class LoopVsStreamBenchmark {

    @Param({"1000", "10000", "100000"})
    private int size;

    private List<Integer> numbers;

    @Setup
    public void setup() {
        numbers = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            numbers.add(i);
        }
    }

    @Benchmark
    public long sumTraditionalLoop() {
        long sum = 0;
        for (int i = 0; i < numbers.size(); i++) {
            sum += numbers.get(i);
        }
        return sum;
    }

    @Benchmark
    public long sumEnhancedLoop() {
        long sum = 0;
        for (Integer number : numbers) {
            sum += number;
        }
        return sum;
    }

    @Benchmark
    public long sumStream() {
        return numbers.stream()
                .mapToLong(Integer::longValue)
                .sum();
    }

    @Benchmark
    public long sumParallelStream() {
        return numbers.parallelStream()
                .mapToLong(Integer::longValue)
                .sum();
    }

    @Benchmark
    public List<Integer> filterTraditionalLoop() {
        List<Integer> result = new ArrayList<>();
        for (Integer number : numbers) {
            if (number % 2 == 0) {
                result.add(number);
            }
        }
        return result;
    }

    @Benchmark
    public List<Integer> filterStream() {
        return numbers.stream()
                .filter(n -> n % 2 == 0)
                .collect(Collectors.toList());
    }

    @Benchmark
    public List<Integer> filterParallelStream() {
        return numbers.parallelStream()
                .filter(n -> n % 2 == 0)
                .collect(Collectors.toList());
    }

    @Benchmark
    public List<Integer> mapTraditionalLoop() {
        List<Integer> result = new ArrayList<>();
        for (Integer number : numbers) {
            result.add(number * 2);
        }
        return result;
    }

    @Benchmark
    public List<Integer> mapStream() {
        return numbers.stream()
                .map(n -> n * 2)
                .collect(Collectors.toList());
    }

    @Benchmark
    public List<Integer> mapParallelStream() {
        return numbers.parallelStream()
                .map(n -> n * 2)
                .collect(Collectors.toList());
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(LoopVsStreamBenchmark.class.getSimpleName())
                .build();

        new Runner(opt).run();
    }
}