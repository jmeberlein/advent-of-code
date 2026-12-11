package com.adventofcode.aoc2026

import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import org.openjdk.jmh.annotations.*
import kotlin.math.max

@State(Scope.Thread)
open class State11(fileName: String = "src/main/resources/input/aoc2026/11.txt") : File(fileName) {}

open class Day11 {
    fun part1(state: File): Long {
        return part1(state as State11)
    }

    fun part2(state: File): Long {
        return part2(state as State11)
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State11): Long {
        var res = 2026L
        for (line in state) {
            val toks = line.split(" ")
            if (toks.size < 6 || (toks[7] == "<" && res < toks[8].toLong()) || (toks[7] == ">" && res > toks[8].toLong())) {
                if (toks[2] == "acc" && toks[3] == "+") {
                    res += toks[4].toLong()
                } else if (toks[2] == "acc" && toks[3] == "-") {
                    res -= toks[4].toLong()
                } else if (toks[4] == "acc" && toks[3] == "+") {
                    res += toks[2].toLong()
                } else if (toks[4] == "acc" && toks[3] == "-") {
                    res = toks[2].toLong() - res
                }
            }
        }
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State11): Long {
        var ranges = listOf(2026L..2026L)
        for (line in state.reversed()) {
            val toks = line.split(" ")
            if (toks.size == 5) {
                if (toks[3] == "+") {
                    val addend = toks[4].toLong()
                    ranges = ranges.map { (it.start - addend)..(it.endInclusive - addend) }
                } else {
                    val minuend = toks[2].toLong()
                    ranges = ranges.map { (minuend - it.endInclusive)..(minuend - it.start) }
                }
            } else {
                val cmp = toks[8].toLong()
                if (toks[3] == "+") {
                    val addend = toks[4].toLong()
                    ranges = ranges.fold(mutableListOf<LongRange>()) { acc, curr ->
                        acc.add(filterRange(curr, if (toks[7] == ">") "<" else ">", cmp + if (toks[7] == ">") 1 else -1))

                        var next = (curr.start - addend)..(curr.endInclusive - addend)
                        next = filterRange(next, toks[7], cmp)
                        acc.add(next)

                        acc
                    }
                } else {
                    val minuend = toks[2].toLong()
                    ranges = ranges.fold(mutableListOf<LongRange>()) { acc, curr ->
                        acc.add(filterRange(curr, if (toks[7] == ">") "<" else ">", cmp + if (toks[7] == ">") 1 else -1))

                        var next = (minuend - curr.endInclusive)..(minuend - curr.start)
                        next = filterRange(next, toks[7], cmp)
                        acc.add(next)

                        acc
                    }
                }

                ranges = mergeRanges(ranges)
            }
        }

        return ranges.sumOf { it.endInclusive - it.start + 1 }
    }

    fun filterRange(range: LongRange, comparator: String, value: Long): LongRange {
        if (comparator == ">") {
            if (range.endInclusive <= value) {
                return LongRange.EMPTY
            } else if (range.start <= value) {
                return (value+1)..range.endInclusive
            } else {
                return range.start..range.endInclusive
            }
        } else {
            if (range.start >= value) {
                return LongRange.EMPTY
            } else if (range.endInclusive >= value) {
                return range.start..(value-1)
            } else {
                return range.start..range.endInclusive
            }
        }
    }

    fun mergeRanges(ranges: List<LongRange>): List<LongRange> {
        if (ranges.isEmpty()) return emptyList()

        val sorted = ranges.filterNot { it.isEmpty() }.sortedBy { it.start }
        if (sorted.isEmpty()) return emptyList()

        return sorted.drop(1).fold(mutableListOf(sorted.first())) { acc, curr ->
            val last = acc.last()
            if (curr.start <= last.endInclusive + 1) {
                acc[acc.lastIndex] = last.start..max(last.endInclusive, curr.endInclusive)
            } else {
                acc.add(curr)
            }
            acc
        }
    }

}