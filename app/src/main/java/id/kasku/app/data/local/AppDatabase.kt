package id.kasku.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import id.kasku.app.data.local.dao.AccountDao
import id.kasku.app.data.local.dao.TransactionDao
import id.kasku.app.data.local.entity.AccountEntity
import id.kasku.app.data.local.entity.CashTransactionEntity

@Database(entities = [AccountEntity::class, CashTransactionEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        const val DB_NAME = "cashbook.db"

        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java, DB_NAME
            ).build().also { instance = it }
        }

        /** Tutup koneksi sebelum menyalin/mengganti berkas basis data. */
        fun close() { instance?.close(); instance = null }

        /** Setelah restore, paksa `get()` membuka ulang berkas yang baru. */
        fun reset() { instance = null }
    }
}
