package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit


@State(Scope.Thread)
open class State17(fileName: String = "src/main/resources/input/aoc2017/17.txt") : File(fileName)

open class Day17 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State17): Long {
        var res = 0L
        var curr = Spinlock(0)
        val steps = state[0].toInt()
        for (i in 1..2017) {
            for (j in 0..<steps) {
                curr = curr.next
            }
            curr.next = Spinlock(i).also {
                it.next = curr.next
            }
            curr = curr.next
        }
        return curr.next.num.toLong()
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State17): Long {
        var res = 0L
        var pos = 0L
        val steps = state[0].toInt()
        for (i in 1..50_000_000L) {
            pos += steps
            pos %= i
            if (pos == 0L) {
                res = i
            }
            pos++
        }
        return res
    }
}