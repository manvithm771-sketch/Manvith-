package com.pixel.callreminderprototype

import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pixel.callreminderprototype.core.designsystem.RemindoTheme
import com.pixel.callreminderprototype.domain.model.AppPermissionStatus
import com.pixel.callreminderprototype.domain.model.DropbuyPricePoint
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.model.DropbuyProductWithHistory
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.model.WeatherSnapshot
import com.pixel.callreminderprototype.feature.account.AccountCreationScreen
import com.pixel.callreminderprototype.feature.automation.AutomationHubScreen
import com.pixel.callreminderprototype.feature.common.NoInternetScreen
import com.pixel.callreminderprototype.feature.dropbuy.DropbuyScreen
import com.pixel.callreminderprototype.feature.dropbuy.DropbuyUiState
import com.pixel.callreminderprototype.feature.faq.FaqScreen
import com.pixel.callreminderprototype.feature.onboarding.PermissionsOnboardingScreen
import com.pixel.callreminderprototype.feature.privacy.PrivacyPolicyScreen
import com.pixel.callreminderprototype.feature.todo.TodoListScreen
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class RemindoScreensUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun noInternetScreenInvokesRetry() {
        var retried = false
        composeRule.setContent {
            RemindoTheme {
                NoInternetScreen(onRetry = { retried = true })
            }
        }
        composeRule.onNodeWithText("No Internet Connection").assertIsDisplayed()
        composeRule.onNodeWithText("Try Again").performClick()
        assertTrue(retried)
    }

    @Test
    fun accountCreationShowsValidationWhenSubmittedEmpty() {
        composeRule.setContent {
            RemindoTheme {
                AccountCreationScreen(onComplete = {})
            }
        }
        composeRule.onNodeWithText("Create your account").assertIsDisplayed()
        composeRule.onNodeWithText("Create Account").performClick()
        composeRule.onNodeWithText("Please enter your first name.").assertIsDisplayed()
    }

    @Test
    fun permissionsOnboardingRendersAllThreePermissionCards() {
        var continued = false
        composeRule.setContent {
            RemindoTheme {
                PermissionsOnboardingScreen(
                    permissionStatus = AppPermissionStatus(
                        notificationsGranted = true,
                        exactAlarmsGranted = false,
                        fullScreenIntentGranted = true,
                        locationGranted = true,
                    ),
                    callingEnabled = true,
                    onRefreshPermissions = {},
                    onExactAlarmSettingsIntent = { Intent() },
                    onFullScreenSettingsIntent = { Intent() },
                    onToggleCallingAccount = {},
                    onContinueToHome = { continued = true },
                    onToast = {},
                )
            }
        }
        composeRule.onNodeWithText("Permissions").assertIsDisplayed()
        composeRule.onNodeWithText("Notifications").assertIsDisplayed()
        composeRule.onNodeWithText("Alarms & reminders").assertIsDisplayed()
        composeRule.onNodeWithText("Voice alert presentation").assertIsDisplayed()
        composeRule.onNodeWithText("Continue to ReminDO").performClick()
        assertTrue(continued)
    }

    @Test
    fun todoListAndAutomationHubRenderNativeCards() {
        val sampleTodo = TodoItem(
            id = "t1",
            title = "Review architecture",
            dueAt = System.currentTimeMillis(),
            hasScheduledTime = true,
        )
        composeRule.setContent {
            RemindoTheme {
                TodoListScreen(
                    todos = listOf(sampleTodo),
                    onOpenAddTodo = {},
                    onOpenCalendar = {},
                    onOpenProgress = {},
                    onCompleteTodo = {},
                    onMarkMissed = {},
                    onDeleteTodo = {},
                    onToast = {},
                )
            }
        }
        composeRule.onNodeWithText("To Do List").assertIsDisplayed()
        composeRule.onNodeWithText("Review architecture").assertIsDisplayed()

        composeRule.setContent {
            RemindoTheme {
                AutomationHubScreen(
                    defaultCity = "Bengaluru",
                    weatherSnapshot = WeatherSnapshot("Bengaluru", 29, "Clear Skies"),
                    onRefreshSnapshot = {},
                    onOpenSetup = {},
                    onOpenWeather = {},
                )
            }
        }
        composeRule.onNodeWithText("Call Weather Report").assertIsDisplayed()
        composeRule.onNodeWithText("Tablets Reminder").assertIsDisplayed()
        composeRule.onNodeWithText("Hydration").assertIsDisplayed()
    }

    @Test
    fun dropbuyFaqAndPrivacyPolicyRenderCleanly() {
        val product = DropbuyProduct(
            id = "d1",
            title = "Sony WH-1000XM5",
            productUrl = "https://www.amazon.in/dp/B09XS7JWHH",
            storeName = "Amazon",
            currentPrice = 24990.0,
            targetPrice = 25000.0,
            initialPrice = 29990.0,
        )
        val point = DropbuyPricePoint(
            id = "pt1",
            productId = "d1",
            price = 24990.0,
            recordedAt = System.currentTimeMillis(),
        )
        composeRule.setContent {
            RemindoTheme {
                DropbuyScreen(
                    uiState = DropbuyUiState(items = listOf(DropbuyProductWithHistory(product, listOf(point)))),
                    onAddProduct = {},
                    onOpenDetail = {},
                    onRefreshAll = {},
                    onDeleteProduct = {},
                )
            }
        }
        composeRule.onNodeWithText("Dropbuy").assertIsDisplayed()
        composeRule.onNodeWithText("Sony WH-1000XM5").assertIsDisplayed()

        composeRule.setContent {
            RemindoTheme {
                FaqScreen(onBack = {})
            }
        }
        composeRule.onNodeWithText("06").assertIsDisplayed()
        composeRule.onNodeWithText("What is Dropbuy, and how does it work?").performClick()

        composeRule.setContent {
            RemindoTheme {
                PrivacyPolicyScreen(onBack = {})
            }
        }
        composeRule.onNodeWithText("Privacy & Policy").assertIsDisplayed()
        composeRule.onNodeWithText("Location Information").assertIsDisplayed()
    }
}
