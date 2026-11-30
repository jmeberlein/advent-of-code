package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs

@State(Scope.Thread)
open class State11(fileName: String = "src/main/resources/input/aoc2017/11.txt") : File(fileName)

open class Day11 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State11): Long {
        var res = 0L
        var pos = IntVector.of(0, 0, 0)
        for (dir in state[0].split(",")) {
            when (dir) {
                "n"  -> pos += IntVector.N
                "nw" -> pos += IntVector.NW
                "ne" -> pos += IntVector.NE
                "s"  -> pos += IntVector.S
                "sw" -> pos += IntVector.SW
                "se" -> pos += IntVector.SE
            }
        }
        return pos.magnitude(Double.POSITIVE_INFINITY).toLong()
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State11): Long {
        var res = 0L
        var pos = IntVector.of(0, 0, 0)
        for (dir in state[0].split(",")) {
            when (dir) {
                "n"  -> pos += IntVector.N
                "nw" -> pos += IntVector.NW
                "ne" -> pos += IntVector.NE
                "s"  -> pos += IntVector.S
                "sw" -> pos += IntVector.SW
                "se" -> pos += IntVector.SE
            }
            if (pos.magnitude(Double.POSITIVE_INFINITY).toLong() > res) {
                res = pos.magnitude(Double.POSITIVE_INFINITY).toLong()
            }
        }
        return res
    }
}