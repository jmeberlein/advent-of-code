package com.adventofcode.aoc2017

class Spinlock(val num: Int) {
    var next = this
}