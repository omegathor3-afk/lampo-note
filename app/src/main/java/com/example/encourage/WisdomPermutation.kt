package com.example.encourage

/**
 * A permutation over [0, space): every index in that range produces a value no
 * other index in the range produces, and the order looks random.
 *
 * That is the whole "never repeated" guarantee for the wisdom bank. The app
 * stores a seed and a counter, not a set of seen lines, so the guarantee costs
 * 12 bytes and never grows, works offline, and survives an app update because
 * the state lives in SharedPreferences, which the backup rules include.
 *
 * A 4-round Feistel network is a bijection on 2^40 values whatever the round
 * function does; cycle-walking trims it to exactly [space] when space is
 * smaller, which keeps the bijection on the smaller range.
 */
object WisdomPermutation {

    const val MAX_SPACE = 1L shl 40

    fun permute(seed: Long, index: Long, space: Long): Long {
        require(space in 1..MAX_SPACE) { "space out of range: $space" }
        if (space == 1L) return 0L
        // The network is a bijection on 2^(2*half) values, and the walk below
        // trims that down to [space]. The domain has to sit just above space or
        // the walk never ends: with a fixed 40-bit domain, a bank of a couple
        // thousand lines needed hundreds of millions of steps per call and a
        // space of one or two never returned at all. Sizing the domain from the
        // space keeps the walk at a handful of steps for any space.
        var bits = 0
        var rest = space - 1
        while (rest > 0) {
            bits++
            rest = rest ushr 1
        }
        val half = (bits + 1) / 2
        var value = index.mod(space)
        do {
            value = feistel(seed, value, half)
        } while (value >= space)
        return value
    }

    private fun feistel(seed: Long, value: Long, half: Int): Long {
        val mask = (1L shl half) - 1
        var left = (value ushr half) and mask
        var right = value and mask
        for (round in 0 until 4) {
            val mixed = left xor mix(seed, round, right, mask)
            left = right
            right = mixed and mask
        }
        return (left shl half) or right
    }

    private fun mix(seed: Long, round: Int, value: Long, mask: Long): Long {
        var z = seed + GOLDEN * (round + 1) + value * MIX_A
        z = (z xor (z ushr 30)) * MIX_A
        z = (z xor (z ushr 27)) * MIX_B
        return (z xor (z ushr 31)) and mask
    }

    private const val GOLDEN = -7046029254386353131L // 0x9E3779B97F4A7C15
    private const val MIX_A = -4658895280553007687L // 0xBF58476D1CE4E5B9
    private const val MIX_B = -7723592293110705685L // 0x94D049BB133111EB
}
