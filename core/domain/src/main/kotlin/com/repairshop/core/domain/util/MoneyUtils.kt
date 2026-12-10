package com.repairshop.core.domain.util

import java.text.DecimalFormat
import kotlin.math.roundToLong

/**
 * Utilities for handling money as Long minor units (cents).
 * 
 * SPEC REQUIREMENT: All money MUST use Long minor units, never Double or Float.
 */
object MoneyUtils {
    /**
     * Convert dollars (or major units) to cents (minor units).
     * Example: 12.50 -> 1250
     */
    fun dollarsToMinorUnits(dollars: Double): Long {
        return (dollars * 100).roundToLong()
    }

    /**
     * Convert cents (minor units) to dollars (major units).
     * Example: 1250 -> 12.50
     */
    fun minorUnitsToDollars(minorUnits: Long): Double {
        return minorUnits / 100.0
    }

    /**
     * Format cents as displayable currency string.
     * Example: 1250 -> "12.50"
     */
    fun formatMinorUnits(minorUnits: Long): String {
        val formatter = DecimalFormat("#,##0.00")
        return formatter.format(minorUnitsToDollars(minorUnits))
    }

    /**
     * Parse user input string to cents.
     * Example: "12.50" -> 1250
     * Returns null if input is invalid.
     */
    fun parseToMinorUnits(input: String): Long? {
        return input.toDoubleOrNull()?.let { dollarsToMinorUnits(it) }
    }
}
