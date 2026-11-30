package com.adventofcode.aoc2017

import org.openjdk.jmh.annotations.*
import com.adventofcode.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.math.abs
import kotlin.jvm.internal.iterator
import kotlin.collections.indexOf

@State(Scope.Thread)
open class State16(fileName: String = "src/main/resources/input/aoc2017/16.txt") : File(fileName)

open class Day16 {
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part1(state: State16): Long {
        var res = 0L
        var dancers = state[0].toMutableList()
        for (step in state[1].split(",")) {
            when (step[0]) {
                's' -> dancers.contrev(0, dancers.size - step.drop(1).toInt(), dancers.size)
                'p' -> dancers.swap(dancers.indexOf(step[1]), dancers.indexOf(step[3]))
                'x' -> {
                    val (a, b) = step.drop(1).split("/").map { it.toInt() }
                    dancers.swap(a, b)
                }
            }
        }
        println(dancers.joinToString(""))
        return res
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.MILLISECONDS)
    fun part2(state: State16): Long {
        var res = 0L
        val initDance = state[1].split(",").map { it[0] to it.drop(1) }
        val condensedDance = mutableListOf<Pair<Char, String>>()
        val scrambles = mutableListOf<List<Int>>()

        var dancers = state[0].toMutableList()
        for (step in initDance) {
            when (step.first) {
                's' -> dancers.contrev(0, dancers.size - step.second.toInt(), dancers.size)
                'p' -> {
                    scrambles.add(dancers.map { it.code - 0x61 })
                    condensedDance.add('d' to scrambles.size.toString())
                    condensedDance.add(step)
                    dancers = state[0].toMutableList()
                }
                'x' -> {
                    val (a, b) = step.second.split("/").map { it.toInt() }
                    dancers.swap(a, b)
                }
            }
        }

        val memoizedDances = mutableListOf<String>()
        dancers = state[0].toMutableList()
        for (i in 0..<1_000_000_000) {
            if (!memoizedDances.contains(dancers.joinToString(""))) {
                memoizedDances.add(dancers.joinToString(""))
            } else {
                break
            }

            for (step in initDance) {
                when (step.first) {
                    's' -> dancers.contrev(0, dancers.size - step.second.toInt(), dancers.size)
                    'p' -> dancers.swap(dancers.indexOf(step.second[0]), dancers.indexOf(step.second[2]))
                    'x' -> {
                        val (a, b) = step.second.split("/").map { it.toInt() }
                        dancers.swap(a, b)
                    }
                    'd' -> {
                        dancers.scramble(scrambles[step.second.toInt()])
                    }
                }
            }
        }

        val loopStart = memoizedDances.indexOf(dancers.joinToString(""))
        println(memoizedDances[loopStart + (1_000_000_000 - loopStart) % (memoizedDances.size - loopStart)])
        return res
    }
}