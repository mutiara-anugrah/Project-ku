package id.kasku.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import id.kasku.app.data.local.entity.CashTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM cashTransaction WHERE isDeleted = 0 ORDER BY date DESC")
    fun active(): Flow<List<CashTransactionEntity>>

    @Query("SELECT * FROM cashTransaction WHERE isDeleted = 1 ORDER BY deletedDate DESC")
    fun trashed(): Flow<List<CashTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(tx: CashTransactionEntity): Long

    @Update
    suspend fun update(tx: CashTransactionEntity)

    @Query("UPDATE cashTransaction SET isDeleted = 1, deletedDate = :now WHERE id = :id")
    suspend fun softDelete(id: Long, now: Long)

    @Query("UPDATE cashTransaction SET isDeleted = 0, deletedDate = 0 WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("SELECT COALESCE(SUM(cash_in), 0) FROM cashTransaction WHERE isDeleted = 0")
    fun totalIn(): Flow<Double>

    @Query("SELECT COALESCE(SUM(cash_out), 0) FROM cashTransaction WHERE isDeleted = 0")
    fun totalOut(): Flow<Double>
}
