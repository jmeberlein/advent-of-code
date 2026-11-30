package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit

@State(Scope.Thread)
open class State02(fileName: String = "src/main/resources/input/aoc2017/02.txt") : File(fileName)

open class Day02 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State02): Long {
        var res = 0L
        for (line in state) {
            var min = Int.MAX_VALUE
            var max = 0
            for (tok in line.split(Regex("\\s+")).map { it.toInt() }) {
                if (tok < min) {
                    min = tok
                }
                if (tok > max) {
                    max = tok
                }
            }
            res += max - min
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State02): Long {
        var res = 0L
        for (line in state) {
            var toks = line.split(Regex("\\s+")).map { it.toInt() }
            outer@ for (i in 0..<toks.size) {
                for (j in 0..<toks.size) {
                    if (i != j && toks[i] % toks[j] == 0) {
                        res += toks[i] / toks[j]
                    }
                }
            }
        }
        return res
    }

}