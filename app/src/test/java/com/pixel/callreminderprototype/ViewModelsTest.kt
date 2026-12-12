package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.DropbuyPricePoint
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.model.DropbuyProductWithHistory
import com.pixel.callreminderprototype.domain.model.ExtractedProductInfo
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.policy.ValidationResult
import com.pixel.callreminderprototype.domain.repository.AppNotifier
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.DropbuyRepository
import com.pixel.callreminderprototype.domain.repository.NetworkMonitor
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.domain.repository.ReminderScheduler
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import com.pixel.callreminderprototype.feature.dropbuy.DropbuyViewModel
import com.pixel.callreminderprototype.feature.reminders.RemindersViewModel
import com.pixel.callreminderprototype.feature.todo.TodoViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun remindersViewModelSavesTogglesDeletesAndReschedules() = runTest(testDispatcher) {
        val reminderRepo = FakeReminderRepository()
        val automationRepo = FakeAutomationRepository()
        val scheduler = FakeReminderScheduler()
        val notifier = FakeAppNotifier()

        val vm = RemindersViewModel(reminderRepo, automationRepo, scheduler, notifier)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }
        val item = ReminderItem(
            id = "r1",
            title = "Team Standup",
            timeMillis = System.currentTimeMillis() + 3_600_000L,
            repeat = RepeatMode.DAILY,
            description = "Join daily sync",
        )

        vm.saveReminder(item)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.visibleReminders.size)
        assertEquals(1, scheduler.rescheduleCount)

        vm.setReminderEnabled("r1", false)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.allReminders.first().enabled)
        assertEquals(2, scheduler.rescheduleCount)

        vm.deleteReminder("r1")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.allReminders.isEmpty())
        assertEquals(listOf("r1"), notifier.cancelledIds)
        assertEquals(3, scheduler.rescheduleCount)

        val validation = vm.validateReminder("", "desc", null, false, 10, 0)
        assertTrue(validation is ValidationResult.Invalid)
    }

    @Test
    fun todoViewModelTracksCreationCompletionMissedAndDelete() = runTest(testDispatcher) {
        val todoRepo = FakeTodoRepository()
        val scheduler = FakeReminderScheduler()
        val notifier = FakeAppNotifier()
        val vm = TodoViewModel(todoRepo, scheduler, notifier)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        val futureDue = System.currentTimeMillis() + 7_200_000L
        vm.addTodo("Submit tax filing", futureDue, hasScheduledTime = true)
        vm.addTodo("Prepare slides", futureDue, hasScheduledTime = false)
        advanceUntilIdle()

        assertEquals(2, vm.uiState.value.todos.size)
        assertEquals(2, vm.uiState.value.activeTodos.size)
        assertTrue(vm.uiState.value.todos.first().hasScheduledTime)

        val firstId = vm.uiState.value.todos[0].id
        val secondId = vm.uiState.value.todos[1].id

        vm.updateTodo(firstId, "Submit tax filing (updated)", futureDue + 3_600_000L, hasScheduledTime = true)
        advanceUntilIdle()
        val editedFirst = vm.uiState.value.todos.first { it.id == firstId }
        assertEquals("Submit tax filing (updated)", editedFirst.title)
        assertEquals(futureDue + 3_600_000L, editedFirst.dueAt)

        vm.markTodoCompleted(firstId)
        vm.markTodoMissed(secondId)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.activeTodos.isEmpty())
        assertEquals(1, vm.uiState.value.progressSummary.completed.size)
        assertEquals(1, vm.uiState.value.progressSummary.missed.size)
        assertEquals(listOf(firstId, firstId, secondId), notifier.cancelledIds)

        vm.deleteTodo(secondId)
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.todos.size)
    }

    @Test
    fun dropbuyViewModelExtractsSavesChecksAndNotifiesOnTargetHit() = runTest(testDispatcher) {
        val repo = FakeDropbuyRepository()
        val notifier = FakeAppNotifier()
        val networkMonitor = FakeNetworkMonitor(online = true)
        val vm = DropbuyViewModel(repo, notifier, OkHttpClient(), networkMonitor)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        var extractedTitle = ""
        vm.extractFromUrl("https://www.amazon.in/dp/B01") { extractedTitle = it.title }
        advanceUntilIdle()
        assertEquals("USB-C Hub", extractedTitle)
        assertEquals("USB-C Hub", vm.uiState.value.extractedInfo?.title)

        val product = DropbuyProduct(
            id = "d1",
            title = "USB-C Hub",
            productUrl = "https://www.amazon.in/dp/B01",
            storeName = "Amazon",
            currentPrice = 1999.0,
            targetPrice = 1500.0,
        )
        var saved = false
        vm.saveProduct(product) { saved = true }
        advanceUntilIdle()
        assertTrue(saved)
        assertEquals(1, vm.uiState.value.items.size)
        assertTrue(notifier.dropbuyAlerts.isEmpty())

        repo.nextCheckPrice = 1399.0
        var checkMessage = ""
        vm.checkPriceNow("d1") { checkMessage = it }
        advanceUntilIdle()
        assertTrue(checkMessage.contains("Target price reached"))
        assertEquals(listOf("d1"), notifier.dropbuyAlerts)
        assertEquals(1, vm.uiState.value.targetReachedCount)

        networkMonitor.setOnline(false)
        var offlineMessage = ""
        vm.checkPriceNow("d1") { offlineMessage = it }
        assertTrue(offlineMessage.contains("offline", ignoreCase = true))

        var manualMessage = ""
        vm.recordManualPrice("d1", 1299.0) { manualMessage = it }
        advanceUntilIdle()
        assertTrue(manualMessage.isNotBlank())

        vm.deleteProduct("d1")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.items.isEmpty())
        assertEquals(listOf("dropbuy_d1"), notifier.cancelledIds)
    }

    private class FakeReminderRepository : ReminderRepository {
        private val state = MutableStateFlow<List<ReminderItem>>(emptyList())
        override val reminders: StateFlow<List<ReminderItem>> = state

        override suspend fun getAllRemindersOnce(): List<ReminderItem> = state.value

        override suspend fun getReminderByIdOnce(id: String): ReminderItem? =
            state.value.find { it.id == id }

        override suspend fun saveReminder(item: ReminderItem) {
            state.value = state.value.filterNot { it.id == item.id } + item
        }

        override suspend fun setReminderEnabled(id: String, enabled: Boolean) {
            state.value = state.value.map { if (it.id == id) it.copy(enabled = enabled) else it }
        }

        override suspend fun deleteReminder(id: String) {
            state.value = state.value.filterNot { it.id == id }
        }

        override suspend fun markReminderCompleted(id: String, occurrenceMillis: Long) {
            state.value = state.value.map {
                if (it.id == id) it.copy(completedOccurrenceAt = occurrenceMillis) else it
            }
        }
    }

    private class FakeAutomationRepository : AutomationRepository {
        private val state = MutableStateFlow<List<AutomationItem>>(emptyList())
        override val automations: StateFlow<List<AutomationItem>> = state

        override suspend fun getAllAutomationsOnce(): List<AutomationItem> = state.value

        override suspend fun getAutomationByIdOnce(id: String): AutomationItem? =
            state.value.find { it.id == id }

        override suspend fun saveAutomation(item: AutomationItem) {
            state.value = state.value.filterNot { it.id == item.id } + item
        }

        override suspend fun setAutomationEnabled(id: String, enabled: Boolean) {
            state.value = state.value.map { if (it.id == id) it.copy(enabled = enabled) else it }
        }

        override suspend fun deleteAutomation(id: String) {
            state.value = state.value.filterNot { it.id == id }
        }
    }

    private class FakeTodoRepository : TodoRepository {
        private val state = MutableStateFlow<List<TodoItem>>(emptyList())
        override val todos: StateFlow<List<TodoItem>> = state
        private var counter = 0

        override suspend fun getAllTodosOnce(): List<TodoItem> = state.value

        override suspend fun getTodoByIdOnce(id: String): TodoItem? =
            state.value.find { it.id == id }

        override suspend fun addTodo(title: String, dueAt: Long?, hasScheduledTime: Boolean) {
            counter++
            val item = TodoItem(
                id = "t$counter",
                title = title,
                dueAt = dueAt,
                hasScheduledTime = hasScheduledTime,
            )
            state.value = state.value + item
        }

        override suspend fun updateTodo(id: String, title: String, dueAt: Long?, hasScheduledTime: Boolean) {
            state.value = state.value.map {
                if (it.id == id) it.copy(title = title.trim(), dueAt = dueAt, hasScheduledTime = hasScheduledTime) else it
            }
        }

        override suspend fun markTodoCompleted(id: String) {
            state.value = state.value.map { if (it.id == id) it.copy(completed = true, missed = false) else it }
        }

        override suspend fun markTodoMissed(id: String) {
            state.value = state.value.map { if (it.id == id) it.copy(missed = true, completed = false) else it }
        }

        override suspend fun deleteTodo(id: String) {
            state.value = state.value.filterNot { it.id == id }
        }
    }

    private class FakeDropbuyRepository : DropbuyRepository {
        private val state = MutableStateFlow<List<DropbuyProductWithHistory>>(emptyList())
        override val productsWithHistory: StateFlow<List<DropbuyProductWithHistory>> = state
        var nextCheckPrice: Double = 1399.0

        override suspend fun getMonitoredProductsOnce(): List<DropbuyProduct> =
            state.value.map { it.product }.filter { it.monitoringEnabled && it.productUrl.isNotBlank() }

        override suspend fun extractProductFromUrl(url: String): Result<ExtractedProductInfo> {
            return Result.success(
                ExtractedProductInfo(
                    title = "USB-C Hub",
                    price = 1999.0,
                    currencySymbol = "₹",
                    storeName = "Amazon",
                )
            )
        }

        override suspend fun saveProduct(product: DropbuyProduct, initialHistoryNote: String) {
            val point = DropbuyPricePoint(
                id = "pt_${product.id}_0",
                productId = product.id,
                price = product.currentPrice,
                recordedAt = System.currentTimeMillis(),
                note = initialHistoryNote,
            )
            state.value = state.value.filterNot { it.product.id == product.id } +
                DropbuyProductWithHistory(product, listOf(point))
        }

        override suspend fun deleteProduct(id: String) {
            state.value = state.value.filterNot { it.product.id == id }
        }

        override suspend fun setMonitoringEnabled(id: String, enabled: Boolean) {
            state.value = state.value.map {
                if (it.product.id == id) it.copy(product = it.product.copy(monitoringEnabled = enabled)) else it
            }
        }

        override suspend fun updatePriceSnapshot(id: String, newPrice: Double, note: String) {
            state.value = state.value.map { entry ->
                if (entry.product.id == id) {
                    val updated = entry.product.copy(currentPrice = newPrice)
                    val pt = DropbuyPricePoint("pt_${entry.history.size}", id, newPrice, System.currentTimeMillis(), note)
                    DropbuyProductWithHistory(updated, entry.history + pt)
                } else entry
            }
        }

        override suspend fun checkProductPrice(id: String): Result<DropbuyProduct> {
            updatePriceSnapshot(id, nextCheckPrice, "Auto check")
            val found = state.value.find { it.product.id == id }?.product
                ?: return Result.failure(IllegalStateException("Missing product"))
            return Result.success(found)
        }
    }

    private class FakeNetworkMonitor(online: Boolean = true) : NetworkMonitor {
        private val state = MutableStateFlow(online)
        override val isOnline: StateFlow<Boolean> = state
        fun setOnline(value: Boolean) {
            state.value = value
        }
        override fun refresh(): Boolean = state.value
    }

    private class FakeReminderScheduler : ReminderScheduler {
        var rescheduleCount = 0
        override fun rescheduleAll() {
            rescheduleCount++
        }
    }

    private class FakeAppNotifier : AppNotifier {
        val cancelledIds = mutableListOf<String>()
        val dropbuyAlerts = mutableListOf<String>()

        override fun showDropbuyPriceAlertNotification(
            productId: String,
            productTitle: String,
            formattedCurrentPrice: String,
            formattedTargetPrice: String,
        ) {
            dropbuyAlerts.add(productId)
        }

        override fun cancelNotification(id: String) {
            cancelledIds.add(id)
        }
    }
}
