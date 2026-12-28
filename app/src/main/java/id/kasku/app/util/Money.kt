package id.kasku.app.util

import java.text.NumberFormat
import java.util.Locale

/** Rupiah tanpa desimal untuk tampilan; seluruh nilai int di aplikasi web induk. */
object Money {
    private val fmt = NumberFormat.getNumberInstance(Locale("in", "ID"))

    fun format(rupiah: Double): String = "Rp" + fmt.format(Math.round(rupiah))

    fun parse(text: String): Double =
        text.replace(".", "").replace(",", ".").filter { it.isDigit() || it == '.' || it == '-' }.toDoubleOrNull() ?: 0.0
}
