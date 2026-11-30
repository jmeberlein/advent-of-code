package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs

@State(Scope.Thread)
open class State12(fileName: String = "src/main/resources/input/aoc2017/12.txt") : File(fileName)

open class Day12 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State12): Long {
        var res = 0L
        var adjacencies = state.associate { 
            val toks = it.split(Regex(",? "))
            toks[0] to toks.drop(2)   
        }
        var group = mutableSetOf<String>()
        var queue = ArrayDeque<String>()
        group.add("0")
        queue.addLast("0")
        while (queue.size > 0) {
            adjacencies[queue.removeFirst()]!!.forEach {
                if (!(it in group)) {
                    group.add(it)
                    queue.addLast(it)
                }
            }
        }
        return group.size.toLong()
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State12): Long {
        var res = 0L
        var adjacencies = state.associate { 
            val toks = it.split(Regex(",? "))
            toks[0] to toks.drop(2)   
        }
        while (adjacencies.size > 0) {
            var group = mutableSetOf<String>()
            var queue = ArrayDeque<String>()
            var start = adjacencies.keys.first()
            group.add(start)
            queue.addLast(start)
            while (queue.size > 0) {
                adjacencies[queue.removeFirst()]!!.forEach {
                    if (!(it in group)) {
                        group.add(it)
                        queue.addLast(it)
                    }
                }
            }
            adjacencies -= group
            res++
        }
        return res
    }
}