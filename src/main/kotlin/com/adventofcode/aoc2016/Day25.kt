package com.adventofcode.aoc2016

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.min
import kotlin.math.max

@State(Scope.Thread)
open class State25(fileName: String = "src/main/resources/input/aoc2016/25.txt") : File(fileName)

open class Day25 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State25): Long {
        var res = 0L
        val interpreter = Assembunny(state)
        var a = 0
        val expected = listOf(0, 1, 0, 1, 0, 1, 0, 1, 0, 1)
        while (true) {
            interpreter.a = a
            interpreter.b = 0
            interpreter.c = 0
            interpreter.d = 0
            interpreter.run()
            if (interpreter.output == expected) {
                break
            }
            a++
        }
        return a.toLong()
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State25): Long {
        var res = 0L
        return res
    }
}