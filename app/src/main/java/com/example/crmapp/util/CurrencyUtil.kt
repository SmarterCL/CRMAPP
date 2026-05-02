package com.example.crmapp.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtil {
    fun formatCLP(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        format.minimumFractionDigits = 0
        format.maximumFractionDigits = 0
        return format.format(amount)
    }
}
