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

class Link(val vec: IntVector, var next: Link? = null, var prev: Link? = null)

class Wire(var head: Link) {
    var tail: Link = this.head

    fun addHead(vec: IntVector) {
        val newLink = Link(vec, next = null, prev = this.head)
        this.head.next = newLink
        this.head = newLink
    }

    fun addTail(vec: IntVector) {
        val newLink = Link(vec, next = this.tail, prev = null)
        this.tail.prev = newLink
        this.tail = newLink
    }

    private fun comb(other: Wire) {
        var curr: Link? = other.head
        while (curr != null) {
            val temp = curr.prev
            curr.prev = curr.next
            curr.next = temp
            curr = temp
        }
        val tempHead = other.head
        other.head = other.tail
        other.tail = tempHead
    }

    fun join(other: Wire) {
        if (this.head.vec == other.head.vec || this.tail.vec == other.tail.vec) {
            this.comb(other)
        }

        if (this.head.vec == other.tail.vec) {
            val nextNode = other.tail.next
            this.head.next = nextNode
            nextNode?.prev = this.head
            if (other.head != other.tail) {
                this.head = other.head
            }
        } else if (this.tail.vec == other.head.vec) {
            val prevNode = other.head.prev
            this.tail.prev = prevNode
            prevNode?.next = this.tail
            if (other.head != other.tail) {
                this.tail = other.tail
            }
        }
    }
}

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
        fillOutRequiredJunctions(grid)

        var wires: MutableSet<Wire>
        
        var j = 0
        do {
            fillOutRequiredJunctions(grid)

            wires = mutableSetOf<Wire>()
            val inChain = Grid(grid.rows, grid.cols) { _,_ -> false }
            for (r in 0 ..< grid.rows) {
                for (c in 0 ..< grid.cols) {
                    if (grid[r, c] != '.' && grid[r, c] != '#' && !inChain[r, c]) {
                        val curr = Wire(Link(IntVector.of(r, c)))
                        inChain[r, c] = true
                        curr.addHead(curr.head.vec + ALLOWED_STEPS[grid[curr.head.vec]]!![0])
                        curr.addTail(curr.tail.vec + ALLOWED_STEPS[grid[curr.tail.vec]]!![1])
                        inChain[curr.head.vec] = true
                        inChain[curr.tail.vec] = true

                        while (grid[curr.head.vec] != '.') {
                            curr.addHead(
                                    curr.head.vec +
                                            ALLOWED_STEPS[grid[curr.head.vec]]!!.first {
                                                !inChain[curr.head.vec + it]
                                            }
                            )
                            inChain[curr.head.vec] = true
                        }
                        while (grid[curr.tail.vec] != '.') {
                            curr.addTail(
                                    curr.tail.vec +
                                            ALLOWED_STEPS[grid[curr.tail.vec]]!!.first {
                                                !inChain[curr.tail.vec + it]
                                            }
                            )
                            inChain[curr.tail.vec] = true
                        }

                        wires.add(curr)
                    }
                }
            }

            wires = reduceWires(wires)
            var i = 0
            while (wires.size > 1 && i++ < 2000) {
                // println("Pass ${i}, ${wires.size} wires")
                for (wire in wires) {
                    val headSteps =
                            listOf(IntVector.UP, IntVector.DOWN, IntVector.LEFT, IntVector.RIGHT).filter() {
                                        grid.getOrDefault(wire.head.vec + it, '#') == '.' &&
                                                wire.head.vec + it != wire.head.prev!!.vec &&
                                                wire.head.vec + it != wire.tail.vec
                                    }
                    if (headSteps.size == 1) {
                        wire.addHead(wire.head.vec + headSteps[0])
                        break
                    }
                    val tailSteps =
                            listOf(IntVector.UP, IntVector.DOWN, IntVector.LEFT, IntVector.RIGHT).filter() {
                                        grid.getOrDefault(wire.tail.vec + it, '#') == '.' &&
                                                wire.tail.vec + it != wire.tail.next!!.vec &&
                                                wire.tail.vec + it != wire.head.vec
                                    }
                    if (tailSteps.size == 1) {
                        wire.addTail(wire.tail.vec + tailSteps[0])
                        break
                    }
                }

                wires = reduceWires(wires)

                for (wire in wires) {
                    paint(grid, wire)
                }
            }
            println("Iteration $j: reduced to ${wires.size} wires")
        } while (wires.size > 1)

        seal(grid, wires.first())
        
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
            for (r in 0 ..< grid.rows) {
                for (c in 0 ..< grid.cols) {
                    if (grid[r, c] == '.') {
                        val (upOpen, downOpen, leftOpen, rightOpen) =
                                OPEN_JUNCTIONS.map { (dir, list) ->
                                    grid.getOrDefault(IntVector.of(r, c) + dir, '#') in list
                                }
                        val (upWall, downWall, leftWall, rightWall) =
                                WALL_JUNCTIONS.map { (dir, list) ->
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

    fun seal(grid: Grid<Char>, wire: Wire) {
        val cap = Wire(Link(wire.tail.next!!.vec))
        cap.addHead(wire.tail.vec)
        cap.addHead(wire.head.vec)
        cap.addHead(wire.head.prev!!.vec)
        paint(grid, cap)
    }

    fun paint(grid: Grid<Char>, wire: Wire) {
        var curr = wire.tail.next!!
        while (curr.next != null) {
            paint(grid, curr)
            curr = curr.next!!
        }
    }

    fun paint(grid: Grid<Char>, link: Link) {
        var curr = link
        val prev = curr.vec - curr.next!!.vec
        val next = curr.prev!!.vec - curr.vec
        if (prev == IntVector.UP && next == IntVector.UP) {
            grid[curr.vec] = '|'
        } else if (prev == IntVector.UP && next == IntVector.LEFT) {
            grid[curr.vec] = '7'
        } else if (prev == IntVector.UP && next == IntVector.RIGHT) {
            grid[curr.vec] = 'F'
        } else if (prev == IntVector.DOWN && next == IntVector.DOWN) {
            grid[curr.vec] = '|'
        } else if (prev == IntVector.DOWN && next == IntVector.LEFT) {
            grid[curr.vec] = 'J'
        } else if (prev == IntVector.DOWN && next == IntVector.RIGHT) {
            grid[curr.vec] = 'L'
        } else if (prev == IntVector.LEFT && next == IntVector.UP) {
            grid[curr.vec] = 'L'
        } else if (prev == IntVector.LEFT && next == IntVector.DOWN) {
            grid[curr.vec] = 'F'
        } else if (prev == IntVector.LEFT && next == IntVector.LEFT) {
            grid[curr.vec] = '-'
        } else if (prev == IntVector.RIGHT && next == IntVector.UP) {
            grid[curr.vec] = 'J'
        } else if (prev == IntVector.RIGHT && next == IntVector.DOWN) {
            grid[curr.vec] = '7'
        } else if (prev == IntVector.RIGHT && next == IntVector.RIGHT) {
            grid[curr.vec] = '-'
        }
    }

    fun reduceWires(wires: Set<Wire>): MutableSet<Wire> {
        val byEndpoint = mutableMapOf<IntVector, Wire>()
        val result = mutableSetOf<Wire>()

        for (wire in wires) {
            // Check if wire's head matches an already-indexed endpoint
            val headMatch = byEndpoint.remove(wire.head.vec)
            if (headMatch != null) {
                byEndpoint.remove(headMatch.head.vec)
                byEndpoint.remove(headMatch.tail.vec)
                result.remove(headMatch)
                wire.join(headMatch)
            }

            // Check if wire's tail matches an already-indexed endpoint
            // (Also handles the case where `wire` bridges two separate chains)
            val tailMatch = byEndpoint.remove(wire.tail.vec)
            if (tailMatch != null && tailMatch !== headMatch) {
                byEndpoint.remove(tailMatch.head.vec)
                byEndpoint.remove(tailMatch.tail.vec)
                result.remove(tailMatch)
                wire.join(tailMatch)
            }

            // Re-index the newly merged endpoints unless the wire closed into a loop
            if (wire.head.vec != wire.tail.vec) {
                byEndpoint[wire.head.vec] = wire
                byEndpoint[wire.tail.vec] = wire
            }
            result.add(wire)
        }

        return result
    }
}
