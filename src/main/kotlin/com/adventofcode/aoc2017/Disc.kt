package com.adventofcode.aoc2017

class Disc(val name: String, var weight: Int) {
    companion object {
        fun of(input: Iterable<String>): Disc {
            val rawData = input.associate { 
                val toks = it.split(Regex("[ ,()]+"))
                toks[0] to Pair(toks[1].toInt(), toks.drop(3))
            }
            val discs = rawData.entries.associate { (key, value) ->
                key to Disc(key, value.first)
            }
            rawData.entries.forEach { (key, value) ->
                discs[key]!!.children.addAll(value.second.map { discs[it]!! })
            }
            var root = discs.values.first()
            var next = discs.values.find { it.children.contains(root) }
            while (next != null) {
                root = next
                next = discs.values.find { it.children.contains(root) }
            }
            return root
        }
    }

    val children = mutableListOf<Disc>()
    private var totalWeight = -1

    fun getTotalWeight(): Int {
        if (totalWeight != -1) return totalWeight

        totalWeight = weight + children.sumOf { it.getTotalWeight() }
        return totalWeight
    }

    fun rebalance(): Int {
        return rebalance(getTotalWeight())
    }

    fun isBalanced(): Boolean {
        if (children.size == 0) return true

        return children.fold(true) { a, b -> a && b.isBalanced() } && 
            children.all { it.getTotalWeight() == children[0].getTotalWeight() }
    }

    fun rebalance(target: Int): Int {
        if (children.size == 0) {
            return target
        } else if (children.size == 1) {
            return children[0].rebalance(target - weight)
        } else if (children.size == 2) {
            if (children[0].getTotalWeight() == children[1].getTotalWeight()) {
                return target - 2*children[0].getTotalWeight()
            } else if (!children[0].isBalanced()) {
                return children[0].rebalance(children[1].getTotalWeight())
            } else {
                return children[1].rebalance(children[0].getTotalWeight())
            }
        } else {
            val newTarget = if (children[0].getTotalWeight() == children[1].getTotalWeight())
                children[0].getTotalWeight()
            else
                children[2].getTotalWeight()
            val imbalancedChild = children.firstOrNull { it.getTotalWeight() != newTarget }
            if (imbalancedChild != null) {
                return imbalancedChild.rebalance(newTarget)
            } else {
                return target - children.size * newTarget
            }
        }
    }
}