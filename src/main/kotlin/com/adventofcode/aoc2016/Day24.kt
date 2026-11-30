package com.adventofcode.aoc2016

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.min
import kotlin.math.max

@State(Scope.Thread)
open class State24(fileName: String = "src/main/resources/input/aoc2016/24.txt") : File(fileName)

open class Day24 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State24): Long {
        var res = 0L
        val pointsOfInterest = mutableMapOf<Int, IntVector>()
        val masterGrid = Grid(state.size, state[0].length) { _,_ -> false}
        for (r in 0..<masterGrid.rows) {
            for (c in 0..<masterGrid.cols) {
                if (state[r][c] == '#') {
                    masterGrid[r, c] = true
                } else if (state[r][c] != '.') {
                    pointsOfInterest.put(state[r][c].digitToInt(), IntVector.of(r, c))
                }
            }
        }
        val distances = IntMatrix(pointsOfInterest.size) { _,_ -> 0 }
        for ((i, start) in pointsOfInterest) {
            val lpaGrid = LPAGrid(masterGrid.rows, masterGrid.cols, start, IntVector.of(0, 0)) {
                r, c -> masterGrid[r, c]
            }
            for ((j, end) in pointsOfInterest) {
                distances[i, j] = lpaGrid.reported[end]
            }
        }

        var minDist = Int.MAX_VALUE
        for (order in (1..<pointsOfInterest.size).toList().allPermutations()) {
            var dist = 0
            var curr = 0
            for (next in order) {
                dist += distances[curr, next]
                curr = next
            }
            if (dist < minDist) {
                minDist = dist
            }
        }
        return minDist.toLong()
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State24): Long {
        val pointsOfInterest = mutableMapOf<Int, IntVector>()
        val masterGrid = Grid(state.size, state[0].length) { _,_ -> false}
        for (r in 0..<masterGrid.rows) {
            for (c in 0..<masterGrid.cols) {
                if (state[r][c] == '#') {
                    masterGrid[r, c] = true
                } else if (state[r][c] != '.') {
                    pointsOfInterest.put(state[r][c].digitToInt(), IntVector.of(r, c))
                }
            }
        }
        val distances = IntMatrix(pointsOfInterest.size) { _,_ -> 0 }
        for ((i, start) in pointsOfInterest) {
            val lpaGrid = LPAGrid(masterGrid.rows, masterGrid.cols, start, IntVector.of(0, 0)) {
                r, c -> masterGrid[r, c]
            }
            for ((j, end) in pointsOfInterest) {
                distances[i, j] = lpaGrid.reported[end]
            }
        }

        var minDist = Int.MAX_VALUE
        for (order in (1..<pointsOfInterest.size).toList().allPermutations()) {
            var dist = 0
            var curr = 0
            for (next in order) {
                dist += distances[curr, next]
                curr = next
            }
            dist += distances[curr, 0]
            if (dist < minDist) {
                minDist = dist
            }
        }
        return minDist.toLong()
    }
}