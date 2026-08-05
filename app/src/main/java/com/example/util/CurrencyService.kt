package com.example.util

data class CurrencyRate(
    val code: String,
    val name: String,
    val symbol: String,
    val rateToUsd: Double // How many USD for 1 unit of currency
)

object CurrencyService {
    val supportedCurrencies = listOf(
        CurrencyRate("USD", "US Dollar", "$", 1.0),
        CurrencyRate("EUR", "Euro", "€", 1.09),
        CurrencyRate("GBP", "British Pound", "£", 1.28),
        CurrencyRate("JPY", "Japanese Yen", "¥", 0.0067),
        CurrencyRate("CAD", "Canadian Dollar", "C$", 0.73),
        CurrencyRate("AUD", "Australian Dollar", "A$", 0.66),
        CurrencyRate("INR", "Indian Rupee", "₹", 0.012),
        CurrencyRate("SGD", "Singapore Dollar", "S$", 0.75),
        CurrencyRate("THB", "Thai Baht", "฿", 0.028),
        CurrencyRate("CHF", "Swiss Franc", "CHF", 1.14)
    )

    fun convert(amount: Double, fromCode: String, toCode: String): Double {
        val fromRate = supportedCurrencies.find { it.code == fromCode }?.rateToUsd ?: 1.0
        val toRate = supportedCurrencies.find { it.code == toCode }?.rateToUsd ?: 1.0
        val amountInUsd = amount * fromRate
        return amountInUsd / toRate
    }

    fun getSymbol(code: String): String {
        return supportedCurrencies.find { it.code == code }?.symbol ?: "$"
    }
}
