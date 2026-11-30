package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs

@State(Scope.Thread)
open class State08(fileName: String = "src/main/resources/input/aoc2017/08.txt") : File(fileName)

open class Day08 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State08): Long {
        var res = 0L
        val registers = mutableMapOf<String, Long>()
        for (line in state) {
            val toks = line.split(" ")
            val targetRegister = toks[0]
            val curr = registers.getOrDefault(targetRegister, 0)
            val comparisonRegister = registers.getOrDefault(toks[4], 0)
            val comparisonValue = toks[6].toLong()
            if (when (toks[5]) {
                ">" -> comparisonRegister > comparisonValue
                ">=" -> comparisonRegister >= comparisonValue
                "<" -> comparisonRegister < comparisonValue
                "<=" -> comparisonRegister <= comparisonValue
                "==" -> comparisonRegister == comparisonValue
                else -> comparisonRegister != comparisonValue
            }) {
                when (toks[1]) {
                    "inc" -> registers.put(targetRegister, curr + toks[2].toLong())
                    "dec" -> registers.put(targetRegister, curr - toks[2].toLong())
                }
            }
        }
        return registers.values.max()
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State08): Long {
        var res = 0L
        val registers = mutableMapOf<String, Long>()
        for (line in state) {
            val toks = line.split(" ")
            val targetRegister = toks[0]
            val curr = registers.getOrDefault(targetRegister, 0)
            val comparisonRegister = registers.getOrDefault(toks[4], 0)
            val comparisonValue = toks[6].toLong()
            if (when (toks[5]) {
                ">" -> comparisonRegister > comparisonValue
                ">=" -> comparisonRegister >= comparisonValue
                "<" -> comparisonRegister < comparisonValue
                "<=" -> comparisonRegister <= comparisonValue
                "==" -> comparisonRegister == comparisonValue
                else -> comparisonRegister != comparisonValue
            }) {
                when (toks[1]) {
                    "inc" -> registers.put(targetRegister, curr + toks[2].toLong())
                    "dec" -> registers.put(targetRegister, curr - toks[2].toLong())
                }
                if (registers[targetRegister]!! > res) {
                    res = registers[targetRegister]!!
                }
            }
        }
        return res
    }
}