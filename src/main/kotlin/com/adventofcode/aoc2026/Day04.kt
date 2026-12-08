package com.adventofcode.aoc2026

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit

@State(Scope.Thread)
open class State04(fileName: String = "src/main/resources/input/aoc2026/04.txt") : File(fileName)

open class Day04 {
    fun part1(state: File): Long {
        return part1(state as State04)
    }

    fun part2(state: File): Int {
        return part2(state as State04)
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State04): Long {
        var res = 0L
        line@ for (line in state) {
            size@ for (size in 1..line.length) {
                for (start in 0..<size) {
                    var color = line[start]
                    var idx = start + size
                    while (idx < line.length) {
                        if (line[idx] == '?' || line[idx] == color) {
                            idx += size
                        } else if (color == '?') {
                            color = line[idx]
                            idx += size
                        } else {
                            continue@size
                        }
                    }
                }
                res += size
                continue@line
            }
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State04): Int {
        var res = 0L
        val line = state.joinToString("")
        size@ for (size in 1..line.length) {
            for (start in 0..<size) {
                var cmp = line[start]
                var idx = start + size
                while (idx < line.length) {
                    if (line[idx] == '?' || line[idx] == cmp) {
                        idx += size
                    } else if (cmp == '?') {
                        cmp = line[idx]
                        idx += size
                    } else {
                        continue@size
                    }
                }
            }
            return size
        }
        return line.length
    }
}
