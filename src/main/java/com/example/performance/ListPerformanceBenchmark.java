package com.example.performance;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.*;
import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class ListPerformanceBenchmark {

    @Param({"100", "1000", "10000"})
    private int size;

    private List<Integer> arrayList;
    private List<Integer> linkedList;
    private List<Integer> arrayListWithCapacity;

    @Setup
    public void setup() {
        arrayList = new ArrayList<>();
        linkedList = new LinkedList<>();
        arrayListWithCapacity = new ArrayList<>(size);

        for (int i = 0; i < size; i++) {
            arrayList.add(i);
            linkedList.add(i);
            arrayListWithCapacity.add(i);
        }
    }

    @Benchmark
    public int arrayListRandomAccess() {
        Random random = new Random(42);
        int sum = 0;
        for (int i = 0; i < 1000; i++) {
            sum += arrayList.get(random.nextInt(size));
        }
        return sum;
    }

    @Benchmark
    public int linkedListRandomAccess() {
        Random random = new Random(42);
        int sum = 0;
        for (int i = 0; i < 1000; i++) {
            sum += linkedList.get(random.nextInt(size));
        }
        return sum;
    }

    @Benchmark
    public List<Integer> arrayListAddition() {
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        return list;
    }

    @Benchmark
    public List<Integer> linkedListAddition() {
        List<Integer> list = new LinkedList<>();
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        return list;
    }

    @Benchmark
    public List<Integer> arrayListWithCapacityAddition() {
        List<Integer> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(i);
        }
        return list;
    }

    @Benchmark
    public int arrayListIteration() {
        int sum = 0;
        for (Integer value : arrayList) {
            sum += value;
        }
        return sum;
    }

    @Benchmark
    public int linkedListIteration() {
        int sum = 0;
        for (Integer value : linkedList) {
            sum += value;
        }
        return sum;
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(ListPerformanceBenchmark.class.getSimpleName())
                .build();

        new Runner(opt).run();
    }
}