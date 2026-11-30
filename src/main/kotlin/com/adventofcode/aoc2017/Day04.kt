package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs

@State(Scope.Thread)
open class State04(fileName: String = "src/main/resources/input/aoc2017/04.txt") : File(fileName)

open class Day04 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State04): Long {
        var res = 0L
        line@ for (line in state) {
            val toks = line.split(" ").sorted()
            for (i in 1..<toks.size) {
                if (toks[i] == toks[i-1]) {
                    continue@line
                }
            }
            res++
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State04): Long {
        var res = 0L
        line@ for (line in state) {
            val toks = line.split(" ").map { it.toCharArray().sorted() }
            for (i in 0..<toks.size) {
                for (j in (i+1)..<toks.size) {
                    if (toks[i] == toks[j]) {
                        continue@line
                    }
                }
            }
            res++
        }
        return res
    }

}