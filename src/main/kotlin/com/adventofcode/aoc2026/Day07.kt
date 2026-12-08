package com.adventofcode.aoc2026

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit

@State(Scope.Thread)
open class State07(fileName: String = "src/main/resources/input/aoc2026/07.txt") : File(fileName) {}

open class Day07 {
    fun part1(state: File): IntVector {
        return part1(state as State07)
    }

    fun part2(state: File): IntVector {
        return part2(state as State07)
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State07): IntVector {
        val parsedInput = state.associate {
            it.split(" ").let {
                it[0] to it.drop(2)
            }
        }
        val evaluatedPoints = mutableMapOf<String, IntVector>()
        val stack = ArrayDeque<String>()
        stack.addLast("SHOVEL")

        // Extract visited values with a BFS, but use random access
        // to read curr, so I can reuse the deque as a stack for evaluation
        var idx = 0
        while (idx < stack.size) {
            val curr = parsedInput[stack[idx++]]!!
            if (curr.size == 3 && !stack.contains(curr[2])) {
                stack.addLast(curr[2])
            }
            if (curr.size == 4 && !stack.contains(curr[1])) {
                stack.addLast(curr[1])
            }
            if (curr.size == 4 && !stack.contains(curr[3])) {
                stack.addLast(curr[3])
            }
        }

        while (stack.size > 0) {
            val curr = stack.removeLast()
            val instr = parsedInput[curr]!!
            if (instr[0] == "at") {
                evaluatedPoints.put(curr, 
                    instr[1].split(",").let { IntVector.of(it[0].toInt(), it[1].toInt()) }
                )
            } else if (instr[0] == "between") {
                evaluatedPoints.put(curr, 
                    (evaluatedPoints[instr[1]]!! + evaluatedPoints[instr[3]]!!) / 2
                )
            } else {
                evaluatedPoints.put(curr, 
                    instr[0].split(",").let { IntVector.of(it[0].toInt(), it[1].toInt()) } + evaluatedPoints[instr[2]]!!
                )
            }
        }

        return evaluatedPoints["SHOVEL"]!!
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State07): IntVector {
        val variables = mutableListOf<String>()
        val parsedInput = state.map { it.split(" ") }

        parsedInput.forEach {
            if (it[0] != "X" && !(it[0] in variables)) {
                variables.add(it[0])
            }

            when (it.size) {
                5 -> {
                    if (it[4] != "X" && !(it[4] in variables)) {
                        variables.add(it[4])
                    }
                }
                6 -> {
                    if (it[3] != "X" && !(it[3] in variables)) {
                        variables.add(it[3])
                    }
                    if (it[5] != "X" && !(it[5] in variables)) {
                        variables.add(it[5])
                    }
                }
            }
            it[0] to it.drop(2)
        }

        variables.add("X")

        var xCol = variables.size
        var yCol = variables.size + 1
        val matrix = Grid(state.size, variables.size + 2) { _,_ -> 0.0 }
        for (r in 0..<matrix.rows) {
            if (parsedInput[r][2] == "at") {
                matrix[r, variables.indexOf(parsedInput[r][0])] = 1.0
                parsedInput[r][3].split(",").let {
                    matrix[r, xCol] = it[0].toDouble()
                    matrix[r, yCol] = it[1].toDouble()
                }
            } else if (parsedInput[r][2] == "between") {
                matrix[r, variables.indexOf(parsedInput[r][0])] = -2.0
                matrix[r, variables.indexOf(parsedInput[r][3])] = 1.0
                matrix[r, variables.indexOf(parsedInput[r][5])] = 1.0
            } else {
                matrix[r, variables.indexOf(parsedInput[r][0])] = -1.0
                matrix[r, variables.indexOf(parsedInput[r][4])] = 1.0
                parsedInput[r][2].split(",").let {
                    matrix[r, xCol] = -it[0].toDouble()
                    matrix[r, yCol] = -it[1].toDouble()
                }
            }
        }

        // Forward elimination
        var pivotRow = 0
        var pivotCol = 0
        while (pivotRow < matrix.rows && pivotCol < matrix.cols) {
            // Current row/col has 0, so search for non-zero value
            if (matrix[pivotRow, pivotCol] == 0.0) {
                var hasPivot = false
                var newPivotRow = pivotRow
                while (++newPivotRow < matrix.rows) {
                    if (matrix[newPivotRow, pivotCol] != 0.0) {
                        hasPivot = true
                        break
                    }
                }

                // System is either dependent or underdetermined. Try next variable
                if (!hasPivot) {
                    pivotCol++
                    continue
                }

                // Swap into place
                for (c in 0..<matrix.cols) {
                    matrix[pivotRow, c] = matrix[newPivotRow, c].also {
                        matrix[newPivotRow, c] = matrix[pivotRow, c]
                    }
                }
            }

            // Subtract from lower rows
            for (r in (pivotRow+1)..<matrix.rows) {
                if (matrix[r, pivotCol] != 0.0) {
                    val multiplier = -matrix[r, pivotCol] / matrix[pivotRow, pivotCol]
                    for (c in pivotCol..<matrix.cols) {
                        matrix[r, c] += matrix[pivotRow, c] * multiplier
                    }
                }
            }

            val curr = matrix[pivotRow, pivotCol]
            for (c in pivotCol..<matrix.cols) {
                matrix[pivotRow, c] /= curr
            }

            pivotRow++
            pivotCol++
        }

        // Backward elimination is redundant because X is in the last pivot column

        return IntVector.of(matrix[matrix.rows-1, xCol], matrix[matrix.rows-1, yCol])
    }
}
