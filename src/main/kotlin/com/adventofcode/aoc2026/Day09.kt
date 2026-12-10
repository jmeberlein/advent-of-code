package com.adventofcode.aoc2026

import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import org.openjdk.jmh.annotations.*

@State(Scope.Thread)
open class State09(fileName: String = "src/main/resources/input/aoc2026/09.txt") : File(fileName) {}

val OPEN_JUNCTIONS =
        mapOf(
                IntVector.UP to listOf('|', 'F', '7'),
                IntVector.DOWN to listOf('|', 'J', 'L'),
                IntVector.LEFT to listOf('-', 'F', 'L'),
                IntVector.RIGHT to listOf('-', 'J', '7')
        )

val WALL_JUNCTIONS =
        mapOf(
                IntVector.UP to listOf('-', 'J', 'L', '#'),
                IntVector.DOWN to listOf('-', 'F', '7', '#'),
                IntVector.LEFT to listOf('|', 'J', '7', '#'),
                IntVector.RIGHT to listOf('|', 'F', 'L', '#')
        )

val ALLOWED_STEPS =
        mapOf(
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
        val grid = Grid(state.size, state[0].length) { r, c -> state[r][c] }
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
        val grid = Grid(state.size, state[0].length) { r, c -> state[r][c] }
        fillOutRequiredJunctions(grid, true)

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

    fun traceToOtherEnd(grid: Grid<Char>, start: IntVector, openDir: IntVector): IntVector {
        var prevDir = openDir
        var curr = start + openDir
        while (grid[curr] != '.') {
            val nextDir = ALLOWED_STEPS[grid[curr]]!!.first { it != prevDir * -1 }
            curr += nextDir
            prevDir = nextDir
        }
        return curr
    }

    fun fillOutRequiredJunctions(grid: Grid<Char>, enableRule3: Boolean = false) {
        var wasUpdated: Boolean
        do {
            wasUpdated = false
            for (r in 0 ..< grid.rows) {
                for (c in 0 ..< grid.cols) {
                    if (grid[r, c] == '.') {
                        val pos = IntVector.of(r, c)
                        val (upOpen, downOpen, leftOpen, rightOpen) =
                                OPEN_JUNCTIONS.map { (dir, list) ->
                                    grid.getOrDefault(pos + dir, '#') in list
                                }
                        val (upWall, downWall, leftWall, rightWall) =
                                WALL_JUNCTIONS.map { (dir, list) ->
                                    grid.getOrDefault(pos + dir, '#') in list
                                }

                        // Rule 1: Two open junctions that need connected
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

                        // Rule 2: In a corner / corridor (two walls)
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

                        // Rule 3: 1 open junction, 1 wall, 2 free '.' cells
                        if (enableRule3 && grid[r, c] == '.') {
                            // UP is open
                            if (upOpen && downWall && !leftWall && !rightWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.UP)
                                if (other == pos + IntVector.LEFT) {
                                    grid[r, c] = 'L'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.RIGHT) {
                                    grid[r, c] = 'J'
                                    wasUpdated = true
                                }
                            }
                            if (upOpen && leftWall && !downWall && !rightWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.UP)
                                if (other == pos + IntVector.DOWN) {
                                    grid[r, c] = 'L'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.RIGHT) {
                                    grid[r, c] = '|'
                                    wasUpdated = true
                                }
                            }
                            if (upOpen && rightWall && !downWall && !leftWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.UP)
                                if (other == pos + IntVector.DOWN) {
                                    grid[r, c] = 'J'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.LEFT) {
                                    grid[r, c] = '|'
                                    wasUpdated = true
                                }
                            }

                            // DOWN is open
                            if (downOpen && upWall && !leftWall && !rightWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.DOWN)
                                if (other == pos + IntVector.LEFT) {
                                    grid[r, c] = 'F'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.RIGHT) {
                                    grid[r, c] = '7'
                                    wasUpdated = true
                                }
                            }
                            if (downOpen && leftWall && !upWall && !rightWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.DOWN)
                                if (other == pos + IntVector.UP) {
                                    grid[r, c] = 'F'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.RIGHT) {
                                    grid[r, c] = '|'
                                    wasUpdated = true
                                }
                            }
                            if (downOpen && rightWall && !upWall && !leftWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.DOWN)
                                if (other == pos + IntVector.UP) {
                                    grid[r, c] = '7'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.LEFT) {
                                    grid[r, c] = '|'
                                    wasUpdated = true
                                }
                            }

                            // LEFT is open
                            if (leftOpen && rightWall && !upWall && !downWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.LEFT)
                                if (other == pos + IntVector.UP) {
                                    grid[r, c] = '7'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.DOWN) {
                                    grid[r, c] = 'J'
                                    wasUpdated = true
                                }
                            }
                            if (leftOpen && upWall && !downWall && !rightWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.LEFT)
                                if (other == pos + IntVector.DOWN) {
                                    grid[r, c] = '-'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.RIGHT) {
                                    grid[r, c] = '7'
                                    wasUpdated = true
                                }
                            }
                            if (leftOpen && downWall && !upWall && !rightWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.LEFT)
                                if (other == pos + IntVector.UP) {
                                    grid[r, c] = '-'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.RIGHT) {
                                    grid[r, c] = 'J'
                                    wasUpdated = true
                                }
                            }

                            // RIGHT is open
                            if (rightOpen && leftWall && !upWall && !downWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.RIGHT)
                                if (other == pos + IntVector.UP) {
                                    grid[r, c] = 'F'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.DOWN) {
                                    grid[r, c] = 'L'
                                    wasUpdated = true
                                }
                            }
                            if (rightOpen && upWall && !downWall && !leftWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.RIGHT)
                                if (other == pos + IntVector.DOWN) {
                                    grid[r, c] = '-'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.LEFT) {
                                    grid[r, c] = 'F'
                                    wasUpdated = true
                                }
                            }
                            if (rightOpen && downWall && !upWall && !leftWall) {
                                val other = traceToOtherEnd(grid, pos, IntVector.RIGHT)
                                if (other == pos + IntVector.UP) {
                                    grid[r, c] = '-'
                                    wasUpdated = true
                                } else if (other == pos + IntVector.LEFT) {
                                    grid[r, c] = 'L'
                                    wasUpdated = true
                                }
                            }
                        }
                    }
                }
            }
        } while (wasUpdated)
    }
}