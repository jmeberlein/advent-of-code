package com.adventofcode.util

fun <T> List<T>.allPermutations(): Iterator<List<T>> {
    return object: Iterator<List<T>> {
        private var indices = IntArray(size) { it }
        private var direction = BooleanArray(size) { false }
        private var hasNext = true

        override fun hasNext(): Boolean {
            return hasNext
        }

        override fun next(): List<T> {
            val res = List(size) { get(indices[it]) }
            val idx = getMobileIndex()
            if (idx == -1) {
                hasNext = false
                return res
            }
            
            val mobile = indices[idx]
            if (direction[idx]) {
                indices[idx] = indices[idx+1].also { indices[idx+1] = indices[idx] }
                direction[idx] = direction[idx+1].also { direction[idx+1] = direction[idx] }
            } else {
                indices[idx] = indices[idx-1].also { indices[idx-1] = indices[idx] }
                direction[idx] = direction[idx-1].also { direction[idx-1] = direction[idx] }
            }
            for (i in indices.indices) {
                if (indices[i] > mobile) {
                    direction[i] = !direction[i]
                }
            }
            return res
        }

        private fun getMobileIndex(): Int {
            var max = -1
            var maxIdx = -1

            for (i in 0..<size) {
                if ((direction[i] && i < indices.lastIndex && indices[i] > indices[i+1] && indices[i] > max) ||
                    (!direction[i] && i > 0 && indices[i] > indices[i-1] && indices[i] > max)) {
                    max = indices[i]
                    maxIdx = i
                }
            }

            return maxIdx
        }
    }
}

fun <T> MutableList<T>.blockSwap(a: Int, b: Int, k: Int) {
    (0..<k).forEach { i->
        this[a+i] = this[b+i].also {
            this[b+i] = this[a+i]
        }
    }
}

// Swaps the blocks [lt, md) and [md, rt)
fun <T> MutableList<T>.contrev(lt: Int, md: Int, rt: Int) {
    var a = lt
    var b = md
    var c = md
    var d = rt

    if (b - a > d - c) {
        for (i in 0..<((d-c)/2)) {
            b--
            d--
            val tmp = this[a]
            this[a] = this[c]
            this[c] = this[d]
            this[d] = this[b]
            this[b] = tmp
            a++
            c++
        }

        for (i in 0..<((b-a)/2)) {
            b--
            d--
            val tmp = this[a]
            this[a] = this[d]
            this[d] = this[b]
            this[b] = tmp
            a++
        }
    } else {
        for (i in 0..<((b-a)/2)) {
            b--
            d--
            val tmp = this[a]
            this[a] = this[c]
            this[c] = this[d]
            this[d] = this[b]
            this[b] = tmp
            a++
            c++
        }

        for (i in 0..<((d-c)/2)) {
            d--
            val tmp = this[a]
            this[a] = this[c]
            this[c] = this[d]
            this[d] = tmp
            a++
            c++
        }
    }

    for (i in 0..<((d-a)/2)) {
        d--
        val tmp = this[a]
        this[a] = this[d]
        this[d] = tmp
        a++
    }
}

fun <T> MutableList<T>.swap(a: Int, b: Int) {
    val tmp = this[a]
    this[a] = this[b]
    this[b] = tmp
}

fun <T> MutableList<T>.scramble(order: List<Int>) {
    val tmp = List(this.size) { this[order[it]] }
    (0..<this.size).forEach { this[it] = tmp[it] }
}