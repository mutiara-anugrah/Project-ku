package id.kasku.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabel `cashTransaction` mengikuti skema berkas cadangan asli:
 * date = epoch milidetik; transactionType 1 masuk / 2 keluar;
 * cash_in / cash_out Rupiah (REAL); accounts = nama akun;
 * isDeleted + deletedDate untuk Sampah; bill/bill2/bill3 URI lampiran.
 */
@Entity(
    tableName = "cashTransaction",
    indices = [
        Index(value = ["accounts"]),
        Index(value = ["date"]),
        Index(value = ["isDeleted"])
    ]
)
data class CashTransactionEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0,
    @ColumnInfo(name = "date") val dateMs: Long,
    @ColumnInfo(name = "transactionType") val transactionType: Int,
    @ColumnInfo(name = "cash_in") val cashIn: Double = 0.0,
    @ColumnInfo(name = "cash_out") val cashOut: Double = 0.0,
    @ColumnInfo(name = "balance") val balance: Double = 0.0,
    @ColumnInfo(name = "notes") val notes: String = "",
    @ColumnInfo(name = "description") val description: String = "",
    @ColumnInfo(name = "bill") val bill: String? = null,
    @ColumnInfo(name = "bill2") val bill2: String? = null,
    @ColumnInfo(name = "bill3") val bill3: String? = null,
    @ColumnInfo(name = "accounts") val accountName: String,
    @ColumnInfo(name = "isDeleted") val isDeleted: Int = 0,
    @ColumnInfo(name = "deletedDate") val deletedDate: Long = 0L
)
