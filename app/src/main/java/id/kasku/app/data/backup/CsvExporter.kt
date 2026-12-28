package id.kasku.app.data.backup

import id.kasku.app.data.local.entity.CashTransactionEntity
import id.kasku.app.util.Dates
import java.io.File
import java.io.FileWriter

/** Ekspor CSV yang langsung dibuka Excel; .xls/PDF native menambah pustaka POI/iText di tahap berikut. */
class CsvExporter {
    fun write(file: File, rows: List<CashTransactionEntity>): File {
        FileWriter(file).use { w ->
            w.append("Tanggal,Waktu,Kategori,Catatan,Akun,Menerima,Membayar\n")
            rows.forEach { t ->
                val cols = listOf(
                    Dates.dayLabel(t.dateMs),
                    Dates.timeLabel(t.dateMs),
                    quote(t.description),
                    quote(t.notes),
                    quote(t.accountName),
                    if (t.transactionType == 1) t.cashIn.toInt().toString() else "",
                    if (t.transactionType == 2) t.cashOut.toInt().toString() else ""
                )
                w.append(cols.joinToString(",")).append("\n")
            }
        }
        return file
    }
    private fun quote(s: String) = "\"" + s.replace("\"", "\"\"") + "\""
}
