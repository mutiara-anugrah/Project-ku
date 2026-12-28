package id.kasku.app.data.backup

import android.database.sqlite.SQLiteDatabase
import id.kasku.app.data.local.dao.AccountDao
import id.kasku.app.data.local.dao.TransactionDao
import id.kasku.app.data.local.entity.AccountEntity
import id.kasku.app.data.local.entity.CashTransactionEntity

/**
 * Membuka cadangan .db aplikasi lama (Restore Data) dengan SQLite framework,
 * lalu menyalin baris ke Room. Insert IGNORE memakai id asli sehingga
 * impor dua kali tidak menduplikat.
 *
 * Skema yang dideteksi:
 *  - accounts(_id, name)
 *  - cashTransaction(id, date, transactionType, cash_in, cash_out, notes,
 *    description, bill, bill2, bill3, accounts, isDeleted, deletedDate)
 */
class OriginalDbImporter(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao
) {
    data class Result(val accounts: Int, val transactions: Int, val trashed: Int)

    suspend fun import(filePath: String): Result {
        val db = SQLiteDatabase.openDatabase(filePath, null, SQLiteDatabase.OPEN_READONLY)
        var accounts = 0
        var transactions = 0
        var trashed = 0
        try {
            db.query("accounts", arrayOf("_id", "name"), null, null, null, null, null).use { c ->
                while (c.moveToNext()) {
                    accountDao.insert(AccountEntity(id = c.getLong(0), name = c.getString(1).orEmpty()))
                    accounts++
                }
            }
            db.query(
                "cashTransaction",
                arrayOf("id", "date", "transactionType", "cash_in", "cash_out", "notes",
                    "description", "bill", "bill2", "bill3", "accounts", "isDeleted", "deletedDate"),
                null, null, null, null, "id ASC"
            ).use { c ->
                while (c.moveToNext()) {
                    val entity = CashTransactionEntity(
                        id = c.getLong(0),
                        dateMs = c.getLong(1),
                        transactionType = c.getInt(2),
                        cashIn = c.getDouble(3),
                        cashOut = c.getDouble(4),
                        notes = c.getString(5).orEmpty(),
                        description = c.getString(6).orEmpty(),
                        bill = if (c.isNull(7)) null else c.getString(7),
                        bill2 = if (c.isNull(8)) null else c.getString(8),
                        bill3 = if (c.isNull(9)) null else c.getString(9),
                        accountName = c.getString(10).orEmpty(),
                        isDeleted = c.getInt(11),
                        deletedDate = c.getLong(12)
                    )
                    transactionDao.insert(entity)
                    if (entity.isDeleted == 1) trashed++ else transactions++
                }
            }
        } finally {
            db.close()
        }
        return Result(accounts, transactions, trashed)
    }
}
