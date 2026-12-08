package com.adventofcode.aoc2026

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.sqrt

@State(Scope.Thread)
open class State06(fileName: String = "src/main/resources/input/aoc2026/06.txt") : File(fileName)

open class Day06 {
    fun part1(state: File): Long {
        return part1(state as State06)
    }

    fun part2(state: File): IntVector {
        return part2(state as State06)
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State06): Long {
        var res = 0L
        // Parse to initial adjacency lists
        val adjacencies = state.associate { line ->
            line.split("-").let {
                it[0] to it[1].split(",").toMutableSet()
            }
        }.let {
            val adjacencies = it.toMutableMap()
            for ((key1, value) in it) {
                for (key2 in value) {
                    if (!(key2 in adjacencies)) {
                        adjacencies.put(key2, mutableSetOf<String>())
                    }
                    adjacencies[key2]!!.add(key1)
                }
            }
            adjacencies
        }

        // Create adjacency matrix and extract corners
        val ids = adjacencies.keys.toList()
        val distances = Grid(ids.size) {
            r, c -> if (r == c) 0 else if (adjacencies[ids[c]]!!.contains(ids[r])) 1 else (3 * ids.size)
        }
        val corners = (0..<ids.size).filter { adjacencies[ids[it]]!!.size == 2 }

        // Floyd-Warshall
        for (k in 0..<ids.size) {
            for (i in 0..<ids.size) {
                for (j in 0..<ids.size) {
                    if (distances[i, j] > distances[i, k] + distances[k, j]) {
                        distances[i, j] = distances[i, k] + distances[k, j]
                    }
                }
            }
        }

        for (r in 0..<ids.size) {
            if (distances[r, corners[0]] == distances[r, corners[1]] &&
                    distances[r, corners[1]] == distances[r, corners[2]]) {
                return ids[r].toLong()
            }
        }

        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State06): IntVector {
        // Parse to initial adjacency lists
        val adjacencies = state.associate { line ->
            line.split("-").let {
                it[0] to it[1].split(",").toMutableSet()
            }
        }.let {
            val adjacencies = it.toMutableMap()
            for ((key1, value) in it) {
                for (key2 in value) {
                    if (!(key2 in adjacencies)) {
                        adjacencies.put(key2, mutableSetOf<String>())
                    }
                    adjacencies[key2]!!.add(key1)
                }
            }
            adjacencies
        }

        // Create adjacency matrix and extract corners
        val ids = adjacencies.keys.toList()
        val distances = Grid(ids.size) {
            r, c -> if (r == c) 0 else if (adjacencies[ids[c]]!!.contains(ids[r])) 1 else (3 * ids.size)
        }
        val corners = (0..<ids.size).filter { adjacencies[ids[it]]!!.size == 2 }

        // Floyd-Warshall
        for (k in 0..<ids.size) {
            for (i in 0..<ids.size) {
                for (j in 0..<ids.size) {
                    if (distances[i, j] > distances[i, k] + distances[k, j]) {
                        distances[i, j] = distances[i, k] + distances[k, j]
                    }
                }
            }
        }

        // If you have two points that form a line parallel to an axis, it's a simple
        // geometry problem to impose *a* coordinate system
        val side = sqrt(ids.size.toDouble()).toInt() - 1
        val corner0 = corners[0]
        val corner1 = if (distances[corners[0], corners[1]] == side * 2) corners[2] else corners[1]
        var rawPoints = arrayOf("1", "2", "3", "2026").map { ids.indexOf(it) }.map {
        // var rawPoints = arrayOf("1", "2", "3", "7").map { ids.indexOf(it) }.map {
            val dist0 = distances[it, corner0]
            val dist1 = distances[it, corner1]
            val y = abs(dist0 + dist1 - side) / 2
            IntVector.of(dist0 - y, y)
        }
        val refPoints = arrayOf(IntVector.of(47, 30), IntVector.of(29, 59), IntVector.of(56, 35))
        // val refPoints = arrayOf(IntVector.of(11, 20), IntVector.of(10, 22), IntVector.of(12, 20))

        // Picked the wrong side for x, so mirror across y = x
        if (abs((rawPoints[1] - rawPoints[0])[0]) == abs((refPoints[1] - refPoints[0])[1]) &&
                abs((rawPoints[2] - rawPoints[0])[0]) == abs((refPoints[2] - refPoints[0])[1])
        ) {
            rawPoints = rawPoints.map { IntVector.of(it[1], it[0]) }
        }

        // x is going the wrong way, so mirror across y = 0
        if ((rawPoints[1] - rawPoints[0])[0] * (refPoints[1] - refPoints[0])[0] < 0) {
            rawPoints = rawPoints.map { IntVector.of(-it[0], it[1]) }
        }

        // y is going the wrong way, so mirror across x = 0
        if ((rawPoints[1] - rawPoints[0])[1] * (refPoints[1] - refPoints[0])[1] < 0) {
            rawPoints = rawPoints.map { IntVector.of(it[0], -it[1]) }
        }

        // Translation is constant, so just use vector math
        return refPoints[0] - rawPoints[0] + rawPoints[3]
    }
}
