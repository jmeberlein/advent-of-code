package com.adventofcode.aoc2026

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.sqrt
import kotlin.math.floor

@State(Scope.Thread)
open class State08(fileName: String = "src/main/resources/input/aoc2026/08.txt") : File(fileName) {}

open class Day08 {
    fun part1(state: File): String {
        return part1(state as State08)
    }

    fun part2(state: File): String {
        return part2(state as State08)
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State08): String {
        var res = ""
        val seed = state[0].split(" ")[1]
        val start = state[1].split(" ")[2].toInt() - 1
        val length = state[2].split(" ")[2].toInt()
        for (i in start..<(start + length)) {
            var curr = i
            while (curr >= seed.length) {
                val floorTriangle = (sqrt(0.25 + 2.0 * (curr - seed.length)) - 0.5).toInt()
                val delta = curr - floorTriangle * (floorTriangle + 1) / 2 - seed.length
                curr = 2 * floorTriangle - delta
            }
            res += seed[curr]
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State08): String {
        var res = ""
        val seed = state[0].split(" ")[1]
        val start = 100_000_000_000_000 + state[1].split(" ")[2].toLong() - 1
        val length = state[2].split(" ")[2].toLong()
        for (i in start..<(start + length)) {
            var curr = i
            while (curr >= seed.length) {
                val floorTriangle = (sqrt(0.25 + 2.0 * (curr - seed.length)) - 0.5).toLong()
                val delta = curr - floorTriangle * (floorTriangle + 1) / 2 - seed.length
                curr = 2 * floorTriangle - delta
            }
            res += seed[curr.toInt()]
        }
        return res
    }
}
