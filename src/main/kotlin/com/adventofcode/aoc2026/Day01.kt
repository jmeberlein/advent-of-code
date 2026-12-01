package com.adventofcode.aoc2026

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.File
import java.util.concurrent.TimeUnit

@State(Scope.Thread)
open class State01(fileName: String = "src/main/resources/input/aoc2026/01.txt") : File(fileName)

open class Day01 {
    fun part1(state: File): Long {
        return part1(state as State01)
    }

    fun part2(state: File): Long {
        return part2(state as State01)
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State01): Long {
        var res = 0L
        val counts = mutableMapOf<String, Int>()
        val ids = mutableListOf<String>()
        for (line in state) {
            if (line in counts) {
                counts.put(line, counts[line]!! + 1)
            } else {
                counts.put(line, 1)
                ids.add(line)
            }
        }
        ids.sortByDescending { counts[it] }
        return ids[0].toLong() * ids[1].toLong() * ids[2].toLong()
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State01): Long {
        var res = 0L
        val counts = mutableMapOf<String, Int>()
        val ids = mutableListOf<String>()
        for (line in state) {
            if (line in counts) {
                counts.put(line, counts[line]!! + 1)
            } else {
                counts.put(line, 1)
                ids.add(line)
            }
        }
        ids.sortBy { counts[it] }
        return ids[0].toLong() * ids[1].toLong() * ids[2].toLong()
    }

}
