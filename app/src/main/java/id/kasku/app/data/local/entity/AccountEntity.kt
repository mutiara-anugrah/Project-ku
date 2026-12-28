package id.kasku.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabel `accounts` sama dengan cadangan aplikasi lama: _id, name.
 * Tidak ada FK ke nama akun di transaksi supaya berkas .db lama tetap terbaca langsung.
 */
@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "_id") val id: Long = 0,
    @ColumnInfo(name = "name") val name: String
)
