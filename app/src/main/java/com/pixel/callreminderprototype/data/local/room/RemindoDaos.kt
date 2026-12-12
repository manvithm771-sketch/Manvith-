package com.pixel.callreminderprototype.data.local.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY time_millis ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY time_millis ASC")
    suspend fun getAllOnce(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ReminderEntity)

    @Query("UPDATE reminders SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Int)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface AutomationDao {
    @Query("SELECT * FROM automations ORDER BY hour ASC, minute ASC")
    fun observeAll(): Flow<List<AutomationEntity>>

    @Query("SELECT * FROM automations ORDER BY hour ASC, minute ASC")
    suspend fun getAllOnce(): List<AutomationEntity>

    @Query("SELECT * FROM automations WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): AutomationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AutomationEntity)

    @Query("UPDATE automations SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Int)

    @Query("DELETE FROM automations WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY created_at DESC")
    fun observeAll(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos ORDER BY created_at DESC")
    suspend fun getAllOnce(): List<TodoEntity>

    @Query("SELECT * FROM todos WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): TodoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TodoEntity)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface DropbuyDao {
    @Transaction
    @Query("SELECT * FROM dropbuy_products ORDER BY created_at DESC")
    fun observeProductsWithHistory(): Flow<List<DropbuyProductWithHistoryRelation>>

    @Query("SELECT * FROM dropbuy_products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: String): DropbuyProductEntity?

    @Query("SELECT * FROM dropbuy_products WHERE monitoring_enabled = 1")
    suspend fun getMonitoredProducts(): List<DropbuyProductEntity>

    @Query("SELECT * FROM dropbuy_products ORDER BY created_at DESC")
    suspend fun getAllProductsOnce(): List<DropbuyProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: DropbuyProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceHistory(point: DropbuyPriceHistoryEntity)

    @Query("UPDATE dropbuy_products SET monitoring_enabled = :enabled WHERE id = :id")
    suspend fun setMonitoringEnabled(id: String, enabled: Int)

    @Query("DELETE FROM dropbuy_products WHERE id = :id")
    suspend fun deleteProduct(id: String)
}

@Dao
interface FeedbackDao {
    @Query("SELECT * FROM feedback_reports ORDER BY created_at DESC")
    fun observeAll(): Flow<List<FeedbackReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: FeedbackReportEntity)
}
