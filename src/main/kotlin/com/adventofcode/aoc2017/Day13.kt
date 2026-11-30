package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs

@State(Scope.Thread)
open class State13(fileName: String = "src/main/resources/input/aoc2017/13.txt") : File(fileName)

open class Day13 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State13): Long {
        var res = 0L
        for (line in state) {
            val (depth, range) = line.split(": ").map { it.toInt() }
            if (range == 1 || depth % (2 * (range - 1)) == 0) {
                res += depth * range
            }
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State13): Long {
        var res = 0L
        val firewalls = state.associate { 
            val toks = it.split(": ")
            toks[0].toInt() to toks[1].toInt()
        }
        var time = 0L
        time@ while (true) {
            for ((depth, range) in firewalls) {
                if (range == 1 || (depth + time) % (2 * (range - 1)) == 0L) {
                    time++
                    continue@time
                }
            }
            return time
        }
    }
}