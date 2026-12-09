package com.adventofcode.aoc2026

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.sqrt
import kotlin.math.floor
import kotlin.collections.firstOrNull
import kotlin.reflect.jvm.internal.impl.resolve.constants.IntValue

@State(Scope.Thread)
open class State09(fileName: String = "src/main/resources/input/aoc2026/09.txt") : File(fileName) {}

val OPEN_JUNCTIONS = mapOf(
    IntVector.UP    to listOf('|', 'F', '7'),
    IntVector.DOWN  to listOf('|', 'J', 'L'),
    IntVector.LEFT  to listOf('-', 'F', 'L'),
    IntVector.RIGHT to listOf('-', 'J', '7')
)

val WALL_JUNCTIONS = mapOf(
    IntVector.UP    to listOf('-', 'J', 'L', '#'),
    IntVector.DOWN  to listOf('-', 'F', '7', '#'),
    IntVector.LEFT  to listOf('|', 'J', '7', '#'),
    IntVector.RIGHT to listOf('|', 'F', 'L', '#')
)

val ALLOWED_STEPS = mapOf(
    '-' to listOf(IntVector.LEFT, IntVector.RIGHT),
    '|' to listOf(IntVector.UP, IntVector.DOWN),
    'J' to listOf(IntVector.LEFT, IntVector.UP),
    'F' to listOf(IntVector.RIGHT, IntVector.DOWN),
    'L' to listOf(IntVector.RIGHT, IntVector.UP),
    '7' to listOf(IntVector.LEFT, IntVector.DOWN),
    '.' to listOf(IntVector.UP, IntVector.DOWN, IntVector.LEFT, IntVector.RIGHT),
)

open class Day09 {
    fun part1(state: File): Long {
        return part1(state as State09)
    }

    fun part2(state: File): Long {
        return part2(state as State09)
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State09): Long {
        var res = 0L
        // Extract to a grid, so the cells are mutable
        val grid = Grid(state.size, state[0].length) { r,c -> state[r][c] }
        fillOutRequiredJunctions(grid)

        for (r in 0..<grid.rows) {
            for (c in 0..<grid.cols) {
                res += (1000 * c + r + 1) * when (grid[r, c]) {
                    '|' -> 2
                    '-' -> 3
                    'F' -> 5
                    '7' -> 7
                    'L' -> 11
                    'J' -> 13
                    else -> 0
                }
            }
        }

        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State09): Long {
        var res = 0L
        // Extract to a grid, so the cells are mutable
        val grid = Grid(state.size, state[0].length) { r,c -> state[r][c] }
        fillOutRequiredJunctions(grid)
        val circuitLength = (0..<grid.rows).sumOf { r -> (0..<grid.cols).count { c -> grid[r, c] != '#' } }
        val circuit = ArrayDeque<IntVector>()
        val visited = ArrayDeque<IntVector>()
        var pos = IntVector.of(0, 1)
        circuit.addLast(IntVector.RIGHT)

        // Generate circuit
        do {
            if (pos[0] == 0 && pos[1] == 0 && circuit.size == circuitLength) {
                break
            }

            var step = if (grid[pos] != '.') {
                ALLOWED_STEPS[grid[pos]]!!.firstOrNull() { it != circuit.last() * -1 && !visited.contains(pos + it) }
            } else {
                ALLOWED_STEPS[grid[pos]]!!.firstOrNull() {
                    OPEN_JUNCTIONS[it]!!.contains(grid.getOrDefault(pos + it, '#')) && it != circuit.last() * -1
                }
            }

            if (grid[pos] == '.' && step == null) {
                ALLOWED_STEPS[grid[pos]]!!.firstOrNull() {
                    // Can't step into a wall
                    !WALL_JUNCTIONS[it]!!.contains(grid.getOrDefault(pos + it, '#')) &&
                    // Don't revisit places
                    !visited.contains(pos + it)
                }
            }

            while (step == null || (pos[0] == 0 && pos[1] == 0)) {
                var last: IntVector
                // Back up to last free cell
                do {
                    last = circuit.removeLast()
                    visited.removeLast()
                    pos -= last
                } while (grid[pos] != '.')

                if (ALLOWED_STEPS[grid[pos]]!!.none { 
                    OPEN_JUNCTIONS[it]!!.contains(grid.getOrDefault(pos + it, '#')) && it != circuit.last() * -1
                }) {
                    val allowedSteps = ALLOWED_STEPS[grid[pos]]!!
                    step = allowedSteps.drop(allowedSteps.indexOf(last) + 1).firstOrNull() {
                        !WALL_JUNCTIONS[it]!!.contains(grid.getOrDefault(pos + it, '#')) &&
                        // Don't revisit places
                        !visited.contains(pos + it)
                    }
                }
            }

            circuit.addLast(step)
            visited.addLast(pos + step)
            pos += step
        } while (true)

        // Print circuit board
        pos = IntVector.of(0, 0)
        for (i in 0..<(circuit.size - 1)) {
            pos += circuit[i]
            if (circuit[i] == IntVector.UP && circuit[i+1] == IntVector.UP) {
                grid[pos] = '|'
            } else if (circuit[i] == IntVector.UP && circuit[i+1] == IntVector.LEFT) {
                grid[pos] = '7'
            } else if (circuit[i] == IntVector.UP && circuit[i+1] == IntVector.RIGHT) {
                grid[pos] = 'F'
            } else if (circuit[i] == IntVector.DOWN && circuit[i+1] == IntVector.DOWN) {
                grid[pos] = '|'
            } else if (circuit[i] == IntVector.DOWN && circuit[i+1] == IntVector.LEFT) {
                grid[pos] = 'J'
            } else if (circuit[i] == IntVector.DOWN && circuit[i+1] == IntVector.RIGHT) {
                grid[pos] = 'L'
            } else if (circuit[i] == IntVector.LEFT && circuit[i+1] == IntVector.UP) {
                grid[pos] = 'L'
            } else if (circuit[i] == IntVector.LEFT && circuit[i+1] == IntVector.DOWN) {
                grid[pos] = 'F'
            } else if (circuit[i] == IntVector.LEFT && circuit[i+1] == IntVector.LEFT) {
                grid[pos] = '-'
            } else if (circuit[i] == IntVector.RIGHT && circuit[i+1] == IntVector.UP) {
                grid[pos] = 'J'
            } else if (circuit[i] == IntVector.RIGHT && circuit[i+1] == IntVector.DOWN) {
                grid[pos] = '7'
            } else if (circuit[i] == IntVector.RIGHT && circuit[i+1] == IntVector.RIGHT) {
                grid[pos] = '-'
            }
        }

        // Get cost
        for (r in 0..<grid.rows) {
            for (c in 0..<grid.cols) {
                res += (1000 * c + r + 1) * when (grid[r, c]) {
                    '|' -> 2
                    '-' -> 3
                    'F' -> 5
                    '7' -> 7
                    'L' -> 11
                    'J' -> 13
                    else -> 0
                }
            }
        }
        
        return res
    }

    fun fillOutRequiredJunctions(grid: Grid<Char>) {
        var wasUpdated: Boolean
        do {
            wasUpdated = false
            for (r in 0..<grid.rows) {
                for (c in 0..<grid.cols) {
                    if (grid[r, c] == '.') {
                        val (upOpen, downOpen, leftOpen, rightOpen) = OPEN_JUNCTIONS.map { (dir, list) ->
                            grid.getOrDefault(IntVector.of(r, c) + dir, '#') in list
                        }
                        val (upWall, downWall, leftWall, rightWall) = WALL_JUNCTIONS.map { (dir, list) ->
                            grid.getOrDefault(IntVector.of(r, c) + dir, '#') in list
                        }

                        // Check if there are two junctions that need connected
                        if (upOpen && downOpen) {
                            grid[r, c] = '|'
                            wasUpdated = true
                        }
                        if (upOpen && leftOpen) {
                            grid[r, c] = 'J'
                            wasUpdated = true
                        }
                        if (upOpen && rightOpen) {
                            grid[r, c] = 'L'
                            wasUpdated = true
                        }
                        if (downOpen && leftOpen) {
                            grid[r, c] = '7'
                            wasUpdated = true
                        }
                        if (downOpen && rightOpen) {
                            grid[r, c] = 'F'
                            wasUpdated = true
                        }
                        if (leftOpen && rightOpen) {
                            grid[r, c] = '-'
                            wasUpdated = true
                        }

                        // Check if I'm in a corner
                        if (upWall && downWall && !leftWall && !rightWall) {
                            grid[r, c] = '-'
                            wasUpdated = true
                        }
                        if (upWall && !downWall && leftWall && !rightWall) {
                            grid[r, c] = 'F'
                            wasUpdated = true
                        }
                        if (upWall && !downWall && !leftWall && rightWall) {
                            grid[r, c] = '7'
                            wasUpdated = true
                        }
                        if (!upWall && downWall && leftWall && !rightWall) {
                            grid[r, c] = 'L'
                            wasUpdated = true
                        }
                        if (!upWall && downWall && !leftWall && rightWall) {
                            grid[r, c] = 'J'
                            wasUpdated = true
                        }
                        if (!upWall && !downWall && leftWall && rightWall) {
                            grid[r, c] = '|'
                            wasUpdated = true
                        }
                    }
                }
            }
        } while (wasUpdated)
    }
}
