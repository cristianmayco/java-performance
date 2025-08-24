package com.example.performance;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.concurrent.TimeUnit;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 10, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(1)
public class ArrayOptimizationBenchmark {

    @Param({"1000", "10000"})
    private int size;

    private int[][] matrix2D;
    private int[] array1D;

    @Setup
    public void setup() {
        matrix2D = new int[size][size];
        array1D = new int[size * size];
        
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                matrix2D[i][j] = i * size + j;
                array1D[i * size + j] = i * size + j;
            }
        }
    }

    @Benchmark
    public long sum2DArrayRowMajor() {
        long sum = 0;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                sum += matrix2D[i][j];
            }
        }
        return sum;
    }

    @Benchmark
    public long sum2DArrayColumnMajor() {
        long sum = 0;
        for (int j = 0; j < size; j++) {
            for (int i = 0; i < size; i++) {
                sum += matrix2D[i][j];
            }
        }
        return sum;
    }

    @Benchmark
    public long sum1DArray() {
        long sum = 0;
        for (int i = 0; i < array1D.length; i++) {
            sum += array1D[i];
        }
        return sum;
    }

    @Benchmark
    public long sum1DArrayCachedLength() {
        long sum = 0;
        int length = array1D.length;
        for (int i = 0; i < length; i++) {
            sum += array1D[i];
        }
        return sum;
    }

    @Benchmark
    public int[] arrayAllocationAndInitialization() {
        int[] array = new int[1000];
        for (int i = 0; i < array.length; i++) {
            array[i] = i;
        }
        return array;
    }

    @Benchmark
    public int[] arrayAllocationWithSystemArraycopy() {
        int[] source = new int[1000];
        for (int i = 0; i < source.length; i++) {
            source[i] = i;
        }
        
        int[] destination = new int[1000];
        System.arraycopy(source, 0, destination, 0, source.length);
        return destination;
    }

    @Benchmark
    public int findElementLinearSearch() {
        int target = size * size - 1;
        for (int i = 0; i < array1D.length; i++) {
            if (array1D[i] == target) {
                return i;
            }
        }
        return -1;
    }

    @Benchmark
    public int findElementBinarySearch() {
        int target = size * size - 1;
        int left = 0, right = array1D.length - 1;
        
        while (left <= right) {
            int mid = left + (right - left) / 2;
            if (array1D[mid] == target) {
                return mid;
            } else if (array1D[mid] < target) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return -1;
    }

    public static void main(String[] args) throws RunnerException {
        Options opt = new OptionsBuilder()
                .include(ArrayOptimizationBenchmark.class.getSimpleName())
                .build();

        new Runner(opt).run();
    }
}