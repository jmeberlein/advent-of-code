package com.adventofcode.aoc2026

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit

@State(Scope.Thread)
open class State05(fileName: String = "src/main/resources/input/aoc2026/05.txt") : File(fileName)

open class Day05 {
    fun part1(state: File): Long {
        return part1(state as State05)
    }

    fun part2(state: File): Long {
        return part2(state as State05)
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State05): Long {
        var res = 0L
        val buttons = state[0].split(' ').map { it.drop(1).dropLast(1) }
        val distances = mutableMapOf(0 to 0)
        val queue = ArrayDeque<Int>()
        queue.addLast(0)

        while (queue.size > 0) {
            val curr = queue.removeFirst()
            for (button in buttons) {
                val next = when {
                    button == "oct" -> curr.toString(8).toInt(10)
                    button == "bksp" -> curr / 10
                    button[0] == '*' -> curr * button.drop(1).toInt()
                    button[0] == '/' -> curr / button.drop(1).toInt()
                    "->" in button -> button.split("->").let {
                        curr.toString(10).replace(it[0], it[1]).toInt(10)
                    }
                    else -> 10 * curr + button.toInt(10)
                }
                if (!(next in distances.keys) && distances[curr]!! < 3) {
                    distances.put(next, distances[curr]!! + 1)
                    queue.addLast(next)
                }
            }
        }

        return distances.keys.fold(0) { a, b -> a + b }
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State05): Long {
        var res = 0L
        val buttons = state[0].split(' ').map { it.drop(1).dropLast(1) }
        val distances = mutableMapOf(0 to 0)
        val queue = ArrayDeque<Int>()
        queue.addLast(0)

        while (queue.size > 0) {
            val curr = queue.removeFirst()
            for (button in buttons) {
                val next = when {
                    button == "oct" -> curr.toString(8).toInt(10)
                    button == "bksp" -> curr / 10
                    button[0] == '*' -> curr * button.drop(1).toInt()
                    button[0] == '/' -> curr / button.drop(1).toInt()
                    "->" in button -> button.split("->").let {
                        curr.toString(10).replace(it[0], it[1]).toInt(10)
                    }
                    else -> 10 * curr + button.toInt(10)
                }
                if (!(next in distances.keys) && next < 10000) {
                    distances.put(next, distances[curr]!! + 1)
                    queue.addLast(next)
                }
            }
        }

        return distances.keys.fold(0) { a, b -> a + b }
    }
}
