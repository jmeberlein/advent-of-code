package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs
import kotlin.jvm.internal.iterator

@State(Scope.Thread)
open class State15(fileName: String = "src/main/resources/input/aoc2017/15.txt") : File(fileName)

open class Day15 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State15): Long {
        var res = 0L
        var a = state[0].split(" ").last().toLong()
        var b = state[1].split(" ").last().toLong()
        for (i in 0..<40_000_000) {
            a = (16807 * a) % 2147483647
            b = (48271 * b) % 2147483647
            if ((a and 0xFFFF) == (b and 0xFFFF)) {
                res++
            }
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State15): Long {
        var res = 0L
        var a = state[0].split(" ").last().toLong()
        var b = state[1].split(" ").last().toLong()
        for (i in 0..<5_000_000) {
            do {
                a = (16807 * a) % 2147483647
            } while (a % 4 != 0L)
            do {
                b = (48271 * b) % 2147483647
            } while (b % 8 != 0L)
            
            if ((a and 0xFFFF) == (b and 0xFFFF)) {
                res++
            }
        }
        return res
    }
}