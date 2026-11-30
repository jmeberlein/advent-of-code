package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs
import kotlin.charArrayOf

@State(Scope.Thread)
open class State10(fileName: String = "src/main/resources/input/aoc2017/10.txt") : File(fileName)

open class Day10 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State10): Long {
        var res = 0L
        var array = (0..<state[0].toInt()).toMutableList()
        var idx = 0
        var skipSize = 0
        for (dist in state[1].split(Regex(",\\s*")).map { it.toInt() }) {
            wrappingReverse(array, idx, idx + dist)
            idx += dist + skipSize++
            idx %= array.size
            // println(array)
        }
        return array[0].toLong() * array[1]
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State10): Long {
        var res = 0L
        var array = (0..<256).toMutableList()
        var distances = state[1].map { it.code }.toMutableList()
        distances.addAll(listOf(17, 31, 73, 47, 23))
        var idx = 0
        var skipSize = 0
        for (i in 0..<64) {
            for (dist in distances) {
                wrappingReverse(array, idx, idx + dist)
                idx += dist + skipSize++
                idx %= array.size
            }
        }
        for (i in 0..<256 step 16) {
            print("%02x".format(array.slice(i..<i+16).fold(0) { a, b -> a xor b }))
        }
        println()
        return res
    }

    fun <T> wrappingReverse(array: MutableList<T>, start: Int, end: Int) {
        var lt = start
        var rt = end
        val len = array.size
        while (lt + 1 < rt) {
            rt--
            array[lt % len] = array[rt % len].also { 
                array[rt % len] = array[lt % len]
            }
            lt++
        }
    }
}