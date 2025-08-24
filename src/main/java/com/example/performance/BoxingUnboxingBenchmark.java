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
public class BoxingUnboxingBenchmark {

    @Param({"10000"})
    private int iterations;

    private List<Integer> integerList;
    private int[] intArray;

    @Setup
    public void setup() {
        integerList = new ArrayList<>(iterations);
        intArray = new int[iterations];
        
        for (int i = 0; i < iterations; i++) {
            integerList.add(i);
            intArray[i] = i;
        }
    }

    @Benchmark
    public long sumWithBoxing() {
        Long sum = 0L;
        for (Integer value : integerList) {
            sum += value;
        }
        return sum;
    }

    @Benchmark
    public long sumWithoutBoxing() {
        long sum = 0L;
        for (int value : intArray) {
            sum += value;
        }
        return sum;
    }

    @Benchmark
    public List<Integer> createListWithAutoboxing() {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }
        return list;
    }

    @Benchmark
    public List<Integer> createListWithExplicitBoxing() {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            list.add(Integer.valueOf(i));
        }
        return list;
    }

    @Benchmark
    public int[] createArrayPrimitive() {
        int[] array = new int[1000];
        for (int i = 0; i < 1000; i++) {
            array[i] = i;
        }
        return array;
    }

    @Benchmark
    public int integerComparison() {
        Integer a = 127;
        Integer b = 127;
        int count = 0;
        for (int i = 0; i < 10000; i++) {
            if (a == b) {
                count++;
            }
        }
        return count;
    }

    @Benchmark
    public int integerComparisonHighValue() {
        Integer a = 1000;
        Integer b = 1000;
        int count = 0;
        for (int i = 0; i < 10000; i++) {
            if (a.equals(b)) {
                count++;
            }
        }
        return count;
    }

    @Benchmark
    public int primitiveComparison() {
        int a = 1000;
        int b = 1000;
        int count = 0;
        for (int i = 0; i < 10000; i++) {
            if (a == b) {
                count++;
            }
        }
        return count;
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(BoxingUnboxingBenchmark.class.getSimpleName())
                .build();

        new Runner(opt).run();
    }
}