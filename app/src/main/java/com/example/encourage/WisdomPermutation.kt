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
        var value = index.mod(space)
        do {
            value = feistel(seed, value)
        } while (value >= space)
        return value
    }

    private const val HALF = 20
    private const val MASK = (1L shl HALF) - 1

    private fun feistel(seed: Long, value: Long): Long {
        var left = (value ushr HALF) and MASK
        var right = value and MASK
        for (round in 0 until 4) {
            val mixed = left xor mix(seed, round, right)
            left = right
            right = mixed and MASK
        }
        return (left shl HALF) or right
    }

    private fun mix(seed: Long, round: Int, value: Long): Long {
        var z = seed + GOLDEN * (round + 1) + value * MIX_A
        z = (z xor (z ushr 30)) * MIX_A
        z = (z xor (z ushr 27)) * MIX_B
        return (z xor (z ushr 31)) and MASK
    }

    private const val GOLDEN = -7046029254386353131L // 0x9E3779B97F4A7C15
    private const val MIX_A = -4658895280553007687L // 0xBF58476D1CE4E5B9
    private const val MIX_B = -7723592293110705685L // 0x94D049BB133111EB
}
