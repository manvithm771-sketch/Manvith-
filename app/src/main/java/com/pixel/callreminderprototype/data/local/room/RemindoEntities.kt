package com.pixel.callreminderprototype.data.local.room

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.DropbuyPricePoint
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.model.DropbuyProductWithHistory
import com.pixel.callreminderprototype.domain.model.FeedbackKind
import com.pixel.callreminderprototype.domain.model.FeedbackReport
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.TodoItem

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "time_millis")
    val timeMillis: Long,
    @ColumnInfo(name = "start_at")
    val startAt: Long,
    @ColumnInfo(name = "language")
    val language: String,
    @ColumnInfo(name = "repeat_mode")
    val repeatMode: String,
    @ColumnInfo(name = "enabled")
    val enabled: Int,
    @ColumnInfo(name = "description")
    val description: String,
    @ColumnInfo(name = "completed_occurrence_at")
    val completedOccurrenceAt: Long?,
    @ColumnInfo(name = "hidden_from_home", defaultValue = "0")
    val hiddenFromHome: Int = 0,
) {
    fun toDomain(): ReminderItem = ReminderItem(
        id = id,
        title = title,
        timeMillis = timeMillis,
        startAt = startAt,
        language = language,
        repeat = RepeatMode.entries.find { it.label == repeatMode } ?: RepeatMode.NONE,
        enabled = enabled == 1,
        description = description,
        completedOccurrenceAt = completedOccurrenceAt,
        hiddenFromHome = hiddenFromHome == 1,
    )

    companion object {
        fun fromDomain(item: ReminderItem): ReminderEntity = ReminderEntity(
            id = item.id,
            title = item.title,
            timeMillis = item.timeMillis,
            startAt = item.startAt,
            language = item.language,
            repeatMode = item.repeat.label,
            enabled = if (item.enabled) 1 else 0,
            description = item.description,
            completedOccurrenceAt = item.completedOccurrenceAt,
            hiddenFromHome = if (item.hiddenFromHome) 1 else 0,
        )
    }
}

@Entity(tableName = "automations")
data class AutomationEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "start_at")
    val startAt: Long,
    @ColumnInfo(name = "type")
    val type: String,
    @ColumnInfo(name = "category")
    val category: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "subtitle")
    val subtitle: String,
    @ColumnInfo(name = "meal_timing")
    val mealTiming: String,
    @ColumnInfo(name = "city")
    val city: String,
    @ColumnInfo(name = "hour")
    val hour: Int,
    @ColumnInfo(name = "minute")
    val minute: Int,
    @ColumnInfo(name = "days_csv")
    val daysCsv: String,
    @ColumnInfo(name = "language")
    val language: String,
    @ColumnInfo(name = "enabled")
    val enabled: Int,
) {
    fun toDomain(): AutomationItem {
        val parsedDays = if (daysCsv.isBlank()) {
            emptyList()
        } else {
            daysCsv.split(",").mapNotNull { it.toIntOrNull() }
        }
        return AutomationItem(
            id = id,
            startAt = startAt,
            type = if (type == AutomationType.WEATHER.name) AutomationType.WEATHER else AutomationType.REMINDER,
            category = AutomationCategory.entries.find { it.key == category } ?: AutomationCategory.AUTO,
            title = title,
            subtitle = subtitle,
            mealTiming = mealTiming,
            city = city,
            hour = hour,
            minute = minute,
            days = parsedDays,
            language = language,
            enabled = enabled == 1,
        )
    }

    companion object {
        fun fromDomain(item: AutomationItem): AutomationEntity = AutomationEntity(
            id = item.id,
            startAt = item.startAt,
            type = item.type.name,
            category = item.category.key,
            title = item.title,
            subtitle = item.subtitle,
            mealTiming = item.mealTiming,
            city = item.city,
            hour = item.hour,
            minute = item.minute,
            daysCsv = item.days.joinToString(","),
            language = item.language,
            enabled = if (item.enabled) 1 else 0,
        )
    }
}

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "completed")
    val completed: Int,
    @ColumnInfo(name = "missed")
    val missed: Int,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "due_at")
    val dueAt: Long?,
    @ColumnInfo(name = "has_scheduled_time", defaultValue = "0")
    val hasScheduledTime: Int = 0,
) {
    fun toDomain(): TodoItem = TodoItem(
        id = id,
        title = title,
        completed = completed == 1,
        missed = missed == 1,
        createdAt = createdAt,
        dueAt = dueAt,
        hasScheduledTime = hasScheduledTime == 1,
    )

    companion object {
        fun fromDomain(item: TodoItem): TodoEntity = TodoEntity(
            id = item.id,
            title = item.title,
            completed = if (item.completed) 1 else 0,
            missed = if (item.missed) 1 else 0,
            createdAt = item.createdAt,
            dueAt = item.dueAt,
            hasScheduledTime = if (item.hasScheduledTime) 1 else 0,
        )
    }
}

@Entity(tableName = "dropbuy_products")
data class DropbuyProductEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "product_url")
    val productUrl: String,
    @ColumnInfo(name = "store_name")
    val storeName: String,
    @ColumnInfo(name = "image_url")
    val imageUrl: String,
    @ColumnInfo(name = "currency_symbol")
    val currencySymbol: String,
    @ColumnInfo(name = "current_price")
    val currentPrice: Double,
    @ColumnInfo(name = "target_price")
    val targetPrice: Double,
    @ColumnInfo(name = "initial_price")
    val initialPrice: Double,
    @ColumnInfo(name = "monitoring_enabled")
    val monitoringEnabled: Int,
    @ColumnInfo(name = "last_checked_at")
    val lastCheckedAt: Long,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "last_error")
    val lastError: String?,
) {
    fun toDomain(): DropbuyProduct = DropbuyProduct(
        id = id,
        title = title,
        productUrl = productUrl,
        storeName = storeName,
        imageUrl = imageUrl,
        currencySymbol = currencySymbol,
        currentPrice = currentPrice,
        targetPrice = targetPrice,
        initialPrice = initialPrice,
        monitoringEnabled = monitoringEnabled == 1,
        lastCheckedAt = lastCheckedAt,
        createdAt = createdAt,
        lastError = lastError,
    )

    companion object {
        fun fromDomain(product: DropbuyProduct): DropbuyProductEntity = DropbuyProductEntity(
            id = product.id,
            title = product.title,
            productUrl = product.productUrl,
            storeName = product.storeName,
            imageUrl = product.imageUrl,
            currencySymbol = product.currencySymbol,
            currentPrice = product.currentPrice,
            targetPrice = product.targetPrice,
            initialPrice = product.initialPrice,
            monitoringEnabled = if (product.monitoringEnabled) 1 else 0,
            lastCheckedAt = product.lastCheckedAt,
            createdAt = product.createdAt,
            lastError = product.lastError,
        )
    }
}

@Entity(
    tableName = "dropbuy_price_history",
    foreignKeys = [
        ForeignKey(
            entity = DropbuyProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index(value = ["product_id"])],
)
data class DropbuyPriceHistoryEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "product_id")
    val productId: String,
    @ColumnInfo(name = "price")
    val price: Double,
    @ColumnInfo(name = "recorded_at")
    val recordedAt: Long,
    @ColumnInfo(name = "note")
    val note: String,
) {
    fun toDomain(): DropbuyPricePoint = DropbuyPricePoint(
        id = id,
        productId = productId,
        price = price,
        recordedAt = recordedAt,
        note = note,
    )
}

data class DropbuyProductWithHistoryRelation(
    @Embedded val product: DropbuyProductEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "product_id",
    )
    val history: List<DropbuyPriceHistoryEntity>,
) {
    fun toDomain(): DropbuyProductWithHistory = DropbuyProductWithHistory(
        product = product.toDomain(),
        history = history.sortedBy { it.recordedAt }.map { it.toDomain() },
    )
}

@Entity(tableName = "feedback_reports")
data class FeedbackReportEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "kind")
    val kind: String,
    @ColumnInfo(name = "subject")
    val subject: String,
    @ColumnInfo(name = "description")
    val description: String,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
) {
    fun toDomain(): FeedbackReport = FeedbackReport(
        id = id,
        kind = FeedbackKind.entries.find { it.name == kind } ?: FeedbackKind.FEATURE_REQUEST,
        subject = subject,
        description = description,
        createdAt = createdAt,
    )
}
