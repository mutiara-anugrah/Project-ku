package id.kasku.app.ui.ledger

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.kasku.app.KaskuApp
import id.kasku.app.data.local.dao.AccountDao
import id.kasku.app.data.local.dao.TransactionDao
import id.kasku.app.data.model.Period
import id.kasku.app.data.model.TxType
import id.kasku.app.data.repository.LedgerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LedgerViewModel(app: Application) : AndroidViewModel(app) {
    private val db = (app as KaskuApp).db
    private val repo = LedgerRepository(db.accountDao(), db.transactionDao())

    var period: Period = Period.ALL
        private set

    val accounts = repo.accounts.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val rows = repo.transactions(period).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val totals = repo.totals(period).stateIn(
        viewModelScope, SharingStarted.Lazily, LedgerRepository.Totals(0.0, 0.0, 0.0)
    )
    val trashed = repo.trashed.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setPeriod(p: Period) { period = p }

    fun add(
        type: TxType,
        amount: Double,
        note: String,
        category: String,
        accountName: String,
        bill: String? = null
    ) = viewModelScope.launch { repo.addEntry(type, amount, note, category, accountName, bill) }

    fun delete(id: Long) = viewModelScope.launch { repo.softDelete(id) }
    fun restore(id: Long) = viewModelScope.launch { repo.restore(id) }
}
