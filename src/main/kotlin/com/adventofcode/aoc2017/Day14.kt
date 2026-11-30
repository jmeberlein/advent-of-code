package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs
import kotlin.jvm.internal.iterator

@State(Scope.Thread)
open class State14(fileName: String = "src/main/resources/input/aoc2017/14.txt") : File(fileName)

open class Day14 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State14): Long {
        var res = 0L
        for (i in 0..<128) {
            for (j in knotHash(state[0] + '-' + i)) {
                res += j.countOneBits()
            }
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State14): Long {
        var res = 0L
        val grid = Grid<Boolean>(128) { _,_ -> false }
        for (i in 0..<128) {
            val hash = knotHash(state[0] + '-' + i)
            for (j in 0..<16) {
                for (k in 0..<8) {
                    if ((hash[j] and (0x80 ushr k)) != 0) {
                        grid[i, 8 * j + k] = true
                    }
                }
            }
        }

        val NEIGHBORS = listOf(IntVector.UP, IntVector.DOWN, IntVector.LEFT, IntVector.RIGHT)
        for (r in 0..<128) {
            for (c in 0..<128) {
                if (grid[r, c]) {
                    res++
                    val queue = ArrayDeque<IntVector>()
                    queue.addLast(IntVector.of(r, c))
                    while (queue.size > 0) {
                        val curr = queue.removeFirst()
                        grid[curr] = false
                        NEIGHBORS.forEach {
                            if (grid.getOrDefault(curr + it, false)) {
                                queue.addLast(curr + it)
                            }
                        }
                    }
                }
            }
        }
        return res
    }

    fun knotHash(input: String): List<Int> {
        var array = (0..<256).toMutableList()
        var distances = input.map { it.code }.toMutableList()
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
        return (0..<256 step 16).map {
            array.slice(it..<it+16).fold(0) { a, b -> a xor b }
        }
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