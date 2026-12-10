package com.adventofcode.aoc2026

import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import org.openjdk.jmh.annotations.*

@State(Scope.Thread)
open class State10(fileName: String = "src/main/resources/input/aoc2026/10.txt") : File(fileName) {}

open class Day10 {
    fun part1(state: File): Long {
        return part1(state as State10)
    }

    fun part2(state: File): Long {
        return part2(state as State10)
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State10): Long {
        var res = 1L
        var start = 0
        while (start < state.size) {
            var end = start
            while (++end < state.size && state[end] != "");

            var totalForGrid = 0
            val height = end - start
            var grid = Grid(height, state[start].length) { r,c -> state[start + r][c] }
            var width = 1 + (1..<grid.cols).first { c -> (0..<grid.rows).all { r -> grid[r,c] == '#' } }
            var dest = IntVector.of(height-2, width-2)

            for (startCol in 0..(grid.cols - width) step (width - 1)) {
                val lpaGrid = LPAGrid(height, width, IntVector.of(1,1), dest) { 
                    r,c -> grid[r, c+startCol] == '#'
                }
                totalForGrid += lpaGrid.reported[dest].toInt()
            }

            start = end + 1
            res *= totalForGrid
        }


        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State10): Long {
        var res = 0L

        return res
    }

}