package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs

@State(Scope.Thread)
open class State06(fileName: String = "src/main/resources/input/aoc2017/06.txt") : File(fileName)

open class Day06 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State06): Long {
        var res = 0L
        val set = hashSetOf<IntVector>()
        val toks = state[0].split(Regex("\\s+"))
        var curr = IntVector(toks.size) { toks[it].toInt() }
        while (!(curr in set)) {
            set.add(curr)
            val start = (0..<curr.size).maxBy { curr[it] }
            curr += distribute(curr.size, start, curr[start])
            res++
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State06): Long {
        var res = 1L
        val set = hashSetOf<IntVector>()
        val toks = state[0].split(Regex("\\s+"))
        var curr = IntVector(toks.size) { toks[it].toInt() }
        while (!(curr in set)) {
            set.add(curr)
            val start = (0..<curr.size).maxBy { curr[it] }
            curr += distribute(curr.size, start, curr[start])
        }
        val ref = curr
        var start = (0..<curr.size).maxBy { curr[it] }
        curr += distribute(curr.size, start, curr[start])
        while (ref != curr) {
            start = (0..<curr.size).maxBy { curr[it] }
            curr += distribute(curr.size, start, curr[start])
            res++
        }
        return res
    }

    fun distribute(size: Int, start: Int, blocks: Int): IntVector {
        val remainder = blocks % size
        val shared = blocks / size
        return IntVector(size) { i ->
            val effectiveIndex = (i - start - 1).mod(size)
            shared + (if (effectiveIndex < remainder) 1 else 0) - (if (i == start) blocks else 0)
        }
    }

}