package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs

@State(Scope.Thread)
open class State09(fileName: String = "src/main/resources/input/aoc2017/09.txt") : File(fileName)

open class Day09 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State09): Long {
        var res = 0L
        for (line in state) {
            res = 0
            var layer = 0
            var isGarbage = false
            var idx = 0
            while (idx < line.length) {
                if (line[idx] == '!') {
                    idx++
                } else if (isGarbage) {
                    if (line[idx] == '>') {
                        isGarbage = false
                    }
                } else {
                    when (line[idx]) {
                        '<' -> isGarbage = true
                        '{' -> layer++
                        '}' -> res += layer--
                    }
                }

                idx++
            }
            // println(res)
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State09): Long {
        var res = 0L
        for (line in state) {
            res = 0
            var layer = 0
            var isGarbage = false
            var idx = 0
            while (idx < line.length) {
                if (isGarbage) {
                    if (line[idx] == '>') {
                        isGarbage = false
                    } else if (line[idx] != '!') {
                        res++
                    }
                } else {
                    if (line[idx] == '<') {
                        isGarbage = true
                    }
                }

                if (line[idx] == '!') idx++

                idx++
            }
            // println(res)
        }
        return res
    }
}