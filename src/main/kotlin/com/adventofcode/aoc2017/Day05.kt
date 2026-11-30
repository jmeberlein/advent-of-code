package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs

@State(Scope.Thread)
open class State05(fileName: String = "src/main/resources/input/aoc2017/05.txt") : File(fileName)

open class Day05 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State05): Long {
        var res = 0L
        val stateMachine = state.map { it.toInt() }.toMutableList()
        var idx = 0
        while (idx >= 0 && idx < stateMachine.size) {
            idx += stateMachine[idx]++
            res++
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State05): Long {
        var res = 0L
        val stateMachine = state.map { it.toInt() }.toMutableList()
        var idx = 0
        while (idx >= 0 && idx < stateMachine.size) {
            var offset = stateMachine[idx]
            stateMachine[idx] += if (offset >= 3) -1 else 1
            idx += offset
            res++
        }
        return res
    }

}