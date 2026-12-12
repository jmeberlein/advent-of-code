package com.adventofcode.aoc2026

import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import org.openjdk.jmh.annotations.*
import java.util.PriorityQueue
import kotlin.math.min

val OFFSETS = listOf(IntVector.UP, IntVector.DOWN, IntVector.LEFT, IntVector.RIGHT)

// Indexed by row % 2
val NEIGHBORS = mapOf(
    0 to listOf(IntVector.of(1,  1), IntVector.of(-1, 1), IntVector.of(-1, -1),
                IntVector.of(1, -1), IntVector.of( 2, 0), IntVector.of(-2,  0)),
    1 to listOf(IntVector.of(1,  1), IntVector.of(-1, 1), IntVector.of(-1, -1),
                IntVector.of(1, -1), IntVector.of( 0, 2), IntVector.of( 0, -2))
)

@State(Scope.Thread)
open class State12(fileName: String = "src/main/resources/input/aoc2026/12.txt") : File(fileName) {}

open class Day12 {
    fun part1(state: File): Long {
        return part1(state as State12)
    }

    fun part2(state: File): Long {
        return part2(state as State12)
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State12): Long {
        var firstRowOfGrid = 0
        while (!state[++firstRowOfGrid].startsWith("#")) ;
        var lastRowOfGrid = firstRowOfGrid
        while (!state[++lastRowOfGrid].isEmpty()) ;
        val gridSize = lastRowOfGrid - firstRowOfGrid
        val step = 2 * gridSize + 5
        val recursiveGrids = (0..<state.size step step).associate {
            state[it].split("\"")[1][0] to ((it + 2) ..< (it + 2 + gridSize)).map { state[it] }
        }
        val nonRecursiveGrids = (0..<state.size step step).associate {
            state[it].split("\"")[1][0] to ((it + 3 + gridSize) ..< (it + 3 + 2 * gridSize)).map { state[it] }
        }

        val initialWeights = mapOf(
            '.' to OFFSETS.associate { it to OFFSETS.associate { it to 1.0 } },
            '#' to OFFSETS.associate { it to OFFSETS.associate { it to Double.POSITIVE_INFINITY } }
        )

        val nonRecursiveWeights = calculateWeights(nonRecursiveGrids, initialWeights)
        val finalWeights = (0..<9).fold(nonRecursiveWeights) { acc, _ -> calculateWeights(recursiveGrids, acc) }

        return finalWeights['T']!![IntVector.LEFT]!![IntVector.RIGHT]!!.toLong() - 1
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State12): Long {
        var res = 0L

        return res
    }

    fun calculateWeights(
            grids: Map<Char, List<String>>,
            weights: Map<Char, Map<IntVector, Map<IntVector, Double>>>
    ): Map<Char, Map<IntVector, Map<IntVector, Double>>> = grids.toList().associate { (key, grid) ->
            val midpoint = grid.size
            val endpoints = listOf(IntVector.of(0, midpoint), IntVector.of(midpoint, 0), IntVector.of(midpoint * 2, midpoint), IntVector.of(midpoint, midpoint * 2))
            key to endpoints.associate { endpoint ->
                val distances = mutableMapOf<IntVector, Double>()
                distances.put(endpoint, 0.0)
                val queue = PriorityQueue<IntVector>(compareBy<IntVector> { distances[it]!! })
                //     distances[it]!! + (endpoints - distances.keys).maxOf { other -> (other - it).magnitude(1.0) }
                // }.thenBy {
                //     (endpoints - distances.keys).maxOf { other -> (other - it).magnitude(1.0) }
                // })
                queue.offer(endpoint)

                while (queue.size > 0) {
                    val curr = queue.poll()
                    NEIGHBORS[curr[0] % 2]!!.forEach { step ->
                        val next = curr + step
                        if (next[0] >= 0 && next[0] <= midpoint*2 && next[1] >= 0 && next[1] <= midpoint*2) {
                            val square = IntVector.of(min(curr[0], next[0])/2, min(curr[1], next[1])/2)
                            val dist = weights[grid[square[0]][square[1]]]!![next - square * 2 - 1]!![curr - square * 2 - 1]!!
                            if (!distances.containsKey(next) || distances[curr]!! + dist < distances[next]!!) {
                                distances.put(next, distances[curr]!! + dist)
                                queue.offer(next)
                            }
                        }
                    }

                    if (endpoints.all { it in distances && queue.peek() in distances && distances[it]!! < distances[queue.peek()]!!}) {
                        break
                    }
                }

                (endpoint - midpoint) / midpoint to endpoints.associate { (it - midpoint) / midpoint to distances[it]!! }
            }
        }
}
