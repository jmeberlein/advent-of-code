package com.adventofcode.aoc2026

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit

@State(Scope.Thread)
open class State03(fileName: String = "src/main/resources/input/aoc2026/03.txt") : File(fileName) {
    val grid = Grid(this.size, this[0].length) { _,_ -> false }
    val trees = mutableListOf<IntVector>()

    init {
        for (r in 0..<grid.rows) {
            for (c in 0..<grid.cols) {
                if (this[r][c] == '#') {
                    grid[r, c] = true
                    trees.add(IntVector.of(r, c))
                }
            }
        }
    }
}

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
        for (i in 0..<state.trees.size) {
            for (j in (i+1)..<state.trees.size) {
                val diag = state.trees[j] - state.trees[i]
                if (diag[0] == diag[1] && state.grid[state.trees[i][0] + diag[0], state.trees[i][1]] && state.grid[state.trees[i][0], state.trees[i][1] + diag[1]]) {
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
        for (i in 0..<state.trees.size) {
            for (j in (i+1)..<state.trees.size) {
                val diag = state.trees[j] - state.trees[i]
                if (diag.magnitude(1.0).toInt() % 2 == 0 && (diag[0] * diag[1] > 0 || diag[1] == 0)) {
                    val rad = diag / 2.0
                    val other1 = state.trees[i] + rad + rad * IntMatrix.CW
                    val other2 = state.trees[i] + rad + rad * IntMatrix.CCW
                    if (state.grid.getOrDefault(other1, false) && state.grid.getOrDefault(other2, false)) {
                        res++
                    }
                }
            }
        }
        return res
    }
}
