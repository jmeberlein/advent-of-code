package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit

@State(Scope.Thread)
open class State01(fileName: String = "src/main/resources/input/aoc2017/01.txt") : File(fileName)

open class Day01 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State01): Long {
        var res = 0L
        for (i in 1..<state[0].length) {
            if (state[0][i] == state[0][i-1]) {
                res += state[0][i].digitToInt()
            }
        }
        if (state[0][0] == state[0][state[0].length-1]) {
            res += state[0][0].digitToInt()
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State01): Long {
        var res = 0L
        var offset = state[0].length / 2
        for (i in 0..<offset) {
            if (state[0][i] == state[0][i+offset]) {
                res += 2 * state[0][i].digitToInt()
            }
        }
        return res
    }

}