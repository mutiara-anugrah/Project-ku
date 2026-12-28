package id.kasku.app.data.model

/** Tipe transaksi mengikuti skema lama: 1 = masuk (Menerima), 2 = keluar (Membayar). */
enum class TxType(val code: Int) {
    IN(1), OUT(2);

    companion object {
        fun fromCode(code: Int): TxType = if (code == 1) IN else OUT
    }
}

/** Rentang periode tab di layar utama. */
enum class Period(val label: String) {
    ALL("Semua"), DAY("Harian"), WEEK("Mingguan"), MONTH("Bulanan"), YEAR("Tahunan");

    companion object {
        val labels get() = entries.map { it.label }
        fun fromLabel(label: String) = entries.firstOrNull { it.label == label } ?: ALL
    }
}
