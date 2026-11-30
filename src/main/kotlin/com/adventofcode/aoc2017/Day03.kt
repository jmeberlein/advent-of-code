package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs

@State(Scope.Thread)
open class State03(fileName: String = "src/main/resources/input/aoc2017/03.txt") : File(fileName)

open class Day03 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State03): Long {
        var res = 0L
        val input = state[0].toInt()
        var oddSqrt = ceil(sqrt(input.toDouble())).toInt()
        if (oddSqrt % 2 == 0) oddSqrt++
        val sideLength = oddSqrt - 1
        val posInRing = input - (oddSqrt - 2) * (oddSqrt - 2)
        val posOnSide = posInRing % sideLength
        res = sideLength / 2L + abs(posOnSide - sideLength / 2L)
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State03): Long {
        var res = 0L
        val input = state[0].toInt()
        val scores = mutableMapOf<IntVector, Int>()
        var pos = IntVector.of(0, 0)
        scores.put(pos, 1)
        var side = 2
        val NEIGHBORS = listOf(
            IntVector.of(-1, -1), IntVector.of(-1,  0), IntVector.of(-1,  1),
            IntVector.of( 0, -1),                       IntVector.of( 0,  1),
            IntVector.of( 1, -1), IntVector.of( 1,  0), IntVector.of( 1,  1),
        )
        while (side < 20) {
            pos += IntVector.RIGHT
            scores.put(pos, NEIGHBORS.sumOf { scores.getOrDefault(pos + it, 0) })
            if (scores.get(pos)!! > input) {
                return scores.get(pos)!!.toLong()
            }

            for (i in 1..<side) {
                pos += IntVector.UP
                scores.put(pos, NEIGHBORS.sumOf { scores.getOrDefault(pos + it, 0) })
                if (scores.get(pos)!! > input) {
                    return scores.get(pos)!!.toLong()
                }
            }
            for (i in 0..<side) {
                pos += IntVector.LEFT
                scores.put(pos, NEIGHBORS.sumOf { scores.getOrDefault(pos + it, 0) })
                if (scores.get(pos)!! > input) {
                    return scores.get(pos)!!.toLong()
                }
            }
            for (i in 0..<side) {
                pos += IntVector.DOWN
                scores.put(pos, NEIGHBORS.sumOf { scores.getOrDefault(pos + it, 0) })
                if (scores.get(pos)!! > input) {
                    return scores.get(pos)!!.toLong()
                }
            }
            for (i in 0..<side) {
                pos += IntVector.RIGHT
                scores.put(pos, NEIGHBORS.sumOf { scores.getOrDefault(pos + it, 0) })
                if (scores.get(pos)!! > input) {
                    return scores.get(pos)!!.toLong()
                }
            }

            side += 2
        }
        return res
    }

}