package com.adventofcode.aoc2026

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit

@State(Scope.Thread)
open class State03(fileName: String = "src/main/resources/input/aoc2026/03.txt") : File(fileName)

open class Day03 {
    fun part1(state: File): Long {
        return part1(state as State03)
    }

    fun part2(state: File): Long {
        return part2(state as State03)
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State03): Long {
        var res = 0L
        val grid = Grid(state.size, state[0].length) { _,_ -> false }
        val trees = mutableListOf<IntVector>()
        for (r in 0..<grid.rows) {
            for (c in 0..<grid.cols) {
                if (state[r][c] == '#') {
                    grid[r, c] = true
                    trees.add(IntVector.of(r, c))
                }
            }
        }

        for (i in 0..<trees.size) {
            for (j in (i+1)..<trees.size) {
                val diag = trees[j] - trees[i]
                if (diag[0] == diag[1] && grid[trees[i][0] + diag[0], trees[i][1]] && grid[trees[i][0], trees[i][1] + diag[1]]) {
                    res++
                }
            }
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State03): Long {
        var res = 0L
        val grid = Grid(state.size, state[0].length) { _,_ -> false }
        val trees = mutableListOf<IntVector>()
        for (r in 0..<grid.rows) {
            for (c in 0..<grid.cols) {
                if (state[r][c] == '#') {
                    grid[r, c] = true
                    trees.add(IntVector.of(r, c))
                }
            }
        }

        for (i in 0..<trees.size) {
            for (j in (i+1)..<trees.size) {
                val diag = trees[j] - trees[i]
                if (diag.magnitude(1.0).toInt() % 2 == 0) {
                    val rad = diag / 2.0
                    val other1 = trees[i] + rad + rad * IntMatrix.CW
                    val other2 = trees[i] + rad + rad * IntMatrix.CCW
                    if (grid.getOrDefault(other1, false) && grid.getOrDefault(other2, false)) {
                        res++
                    }
                }
            }
        }
        return res / 2
    }
}
