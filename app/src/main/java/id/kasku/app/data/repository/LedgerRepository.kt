package id.kasku.app.data.repository

import id.kasku.app.data.local.dao.AccountDao
import id.kasku.app.data.local.dao.TransactionDao
import id.kasku.app.data.local.entity.CashTransactionEntity
import id.kasku.app.data.model.Period
import id.kasku.app.data.model.TxType
import id.kasku.app.util.Dates
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** Satu-satunya tempat aturan agregasi; UI hanya mengamati hasil. */
class LedgerRepository(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao
) {
    val accounts = accountDao.all()

    fun transactions(period: Period, accountName: String? = null) =
        transactionDao.active().map { all ->
            val (from, to) = Dates.range(period)
            all.filter { t ->
                (accountName == null || t.accountName == accountName) &&
                    (from == null || t.dateMs >= from) && (to == null || t.dateMs < to)
            }
        }

    fun totals(period: Period, accountName: String? = null) =
        transactions(period, accountName).map { rows ->
            val inSum = rows.filter { it.transactionType == TxType.IN.code }.sumOf { it.cashIn }
            val outSum = rows.filter { it.transactionType == TxType.OUT.code }.sumOf { it.cashOut }
            Totals(inSum, outSum, inSum - outSum)
        }

    suspend fun addEntry(
        type: TxType,
        amount: Double,
        note: String,
        category: String,
        accountName: String,
        bill: String? = null
    ) {
        transactionDao.insert(
            CashTransactionEntity(
                dateMs = System.currentTimeMillis(),
                transactionType = type.code,
                cashIn = if (type == TxType.IN) amount else 0.0,
                cashOut = if (type == TxType.OUT) amount else 0.0,
                notes = note,
                description = category,
                accountName = accountName,
                bill = bill
            )
        )
    }

    suspend fun softDelete(id: Long) = transactionDao.softDelete(id, System.currentTimeMillis())
    suspend fun restore(id: Long) = transactionDao.restore(id)
    val trashed = transactionDao.trashed()

    data class Totals(val cashIn: Double, val cashOut: Double, val balance: Double)
}
