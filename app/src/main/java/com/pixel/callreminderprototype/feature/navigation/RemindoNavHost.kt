package com.pixel.callreminderprototype.feature.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pixel.callreminderprototype.core.designsystem.components.MainTab
import com.pixel.callreminderprototype.core.designsystem.components.RemindoBottomNav
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.IncomingCallPayload
import com.pixel.callreminderprototype.feature.account.AccountCreationScreen
import com.pixel.callreminderprototype.feature.automation.AutomationCategoryScreen
import com.pixel.callreminderprototype.feature.automation.AutomationHubScreen
import com.pixel.callreminderprototype.feature.automation.AutomationItemEditorScreen
import com.pixel.callreminderprototype.feature.automation.AutomationViewModel
import com.pixel.callreminderprototype.feature.calendar.RemindersCalendarScreen
import com.pixel.callreminderprototype.feature.calendar.TodoCalendarScreen
import com.pixel.callreminderprototype.feature.dropbuy.DropbuyDetailScreen
import com.pixel.callreminderprototype.feature.dropbuy.DropbuyEditorScreen
import com.pixel.callreminderprototype.feature.dropbuy.DropbuyScreen
import com.pixel.callreminderprototype.feature.dropbuy.DropbuyViewModel
import com.pixel.callreminderprototype.feature.faq.FaqScreen
import com.pixel.callreminderprototype.feature.feedback.FeedbackIssuesScreen
import com.pixel.callreminderprototype.feature.feedback.FeedbackViewModel
import com.pixel.callreminderprototype.feature.home.ReminderHomeScreen
import com.pixel.callreminderprototype.feature.onboarding.PermissionsOnboardingScreen
import com.pixel.callreminderprototype.feature.privacy.PrivacyPolicyScreen
import com.pixel.callreminderprototype.feature.progress.TodoProgressScreen
import com.pixel.callreminderprototype.feature.reminders.ReminderDetailScreen
import com.pixel.callreminderprototype.feature.reminders.ReminderEditorScreen
import com.pixel.callreminderprototype.feature.reminders.RemindersListScreen
import com.pixel.callreminderprototype.feature.reminders.RemindersViewModel
import com.pixel.callreminderprototype.feature.session.AppSessionViewModel
import com.pixel.callreminderprototype.feature.settings.CallingSetupSubScreen
import com.pixel.callreminderprototype.feature.settings.GeneralSettingsSubScreen
import com.pixel.callreminderprototype.feature.settings.PermissionsScreen
import com.pixel.callreminderprototype.feature.settings.SettingsHomeScreen
import com.pixel.callreminderprototype.feature.settings.SettingsViewModel
import com.pixel.callreminderprototype.feature.settings.VoiceSettingsSubScreen
import com.pixel.callreminderprototype.feature.settings.WeatherSettingsSubScreen
import com.pixel.callreminderprototype.feature.todo.TodoEditorScreen
import com.pixel.callreminderprototype.feature.todo.TodoListScreen
import com.pixel.callreminderprototype.feature.todo.TodoViewModel
import com.pixel.callreminderprototype.feature.weather.AddWeatherScreen
import com.pixel.callreminderprototype.feature.weather.WeatherReportScreen
import com.pixel.callreminderprototype.feature.weather.WeatherViewModel

private object Routes {
    const val HOME = "home"
    const val REMINDERS_LIST = "reminders_list"
    const val REMINDERS_CALENDAR = "reminders_calendar"
    const val REMINDER_DETAIL = "reminder_detail/{id}/{index}"
    const val REMINDER_EDITOR = "reminder_editor?id={id}"
    const val AUTOMATION = "automation"
    const val AUTOMATION_CATEGORY = "automation_category/{category}"
    const val AUTOMATION_ITEM_EDITOR = "automation_item_editor/{category}?id={id}"
    const val WEATHER_REPORT = "weather_report"
    const val ADD_WEATHER = "add_weather?id={id}"
    const val TODO = "todo"
    const val TODO_EDITOR = "todo_editor?id={id}"
    const val TODO_CALENDAR = "todo_calendar"
    const val TODO_PROGRESS = "todo_progress"
    const val DROPBUY = "dropbuy"
    const val DROPBUY_DETAIL = "dropbuy_detail/{id}"
    const val DROPBUY_EDITOR = "dropbuy_editor?id={id}"
    const val SETTINGS = "settings"
    const val SETTINGS_GENERAL = "settings_general"
    const val SETTINGS_WEATHER = "settings_weather"
    const val SETTINGS_VOICE = "settings_voice"
    const val SETTINGS_CALLING = "settings_calling"
    const val SETTINGS_PERMISSIONS = "settings_permissions"
    const val SETTINGS_POLICY = "settings_policy"
    const val SETTINGS_FAQ = "settings_faq"
    const val SETTINGS_FEEDBACK = "settings_feedback"
}

@Composable
fun RemindoAppRoot(
    requestedTab: String? = null,
    onConsumeRequestedTab: () -> Unit = {},
) {
    val sessionVm: AppSessionViewModel = hiltViewModel()
    val remindersVm: RemindersViewModel = hiltViewModel()
    val automationVm: AutomationViewModel = hiltViewModel()
    val weatherVm: WeatherViewModel = hiltViewModel()
    val todoVm: TodoViewModel = hiltViewModel()
    val dropbuyVm: DropbuyViewModel = hiltViewModel()
    val settingsVm: SettingsViewModel = hiltViewModel()
    val feedbackVm: FeedbackViewModel = hiltViewModel()

    val sessionState by sessionVm.uiState.collectAsStateWithLifecycle()
    val isSubmittingAccount by sessionVm.isSubmittingAccount.collectAsStateWithLifecycle()
    val permissionStatus by sessionVm.permissionStatus.collectAsStateWithLifecycle()
    val callingEnabled by sessionVm.callingEnabled.collectAsStateWithLifecycle()

    val remindersState by remindersVm.uiState.collectAsStateWithLifecycle()
    val automationState by automationVm.uiState.collectAsStateWithLifecycle()
    val weatherState by weatherVm.uiState.collectAsStateWithLifecycle()
    val todoState by todoVm.uiState.collectAsStateWithLifecycle()
    val dropbuyState by dropbuyVm.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsVm.uiState.collectAsStateWithLifecycle()
    val feedbackReports by feedbackVm.reports.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(sessionState.toastMessage) {
        sessionState.toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            sessionVm.clearToast()
        }
    }

    // Strict Flow: Account Creation -> Permissions Onboarding -> Home
    if (sessionState.userAccount == null) {
        Box(modifier = Modifier.fillMaxSize()) {
            AccountCreationScreen(
                isSubmitting = isSubmittingAccount,
                hasLocationPermission = { sessionVm.hasLocationPermission() },
                onDetectCity = { sessionVm.detectCity() },
                onComplete = { account ->
                    sessionVm.submitAccount(account) { notice ->
                        sessionVm.showToast(notice ?: "Account created! Complete permissions to continue.")
                    }
                },
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
            )
        }
        return
    }

    if (!sessionState.onboardingCompleted) {
        Box(modifier = Modifier.fillMaxSize()) {
            PermissionsOnboardingScreen(
                permissionStatus = permissionStatus,
                callingEnabled = callingEnabled,
                onRefreshPermissions = sessionVm::refreshPermissions,
                onExactAlarmSettingsIntent = sessionVm::exactAlarmSettingsIntent,
                onFullScreenSettingsIntent = sessionVm::fullScreenSettingsIntent,
                onToggleCallingAccount = sessionVm::setCallingEnabled,
                onContinueToHome = sessionVm::completeOnboarding,
                onToast = sessionVm::showToast,
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 84.dp),
            )
        }
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME

    LaunchedEffect(requestedTab) {
        val destination = when (requestedTab) {
            "todo" -> Routes.TODO
            "dropbuy" -> Routes.DROPBUY
            else -> null
        }
        if (destination != null) {
            navController.navigate(destination) {
                popUpTo(Routes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
            onConsumeRequestedTab()
        }
    }

    val showBottomNav = currentRoute in setOf(
        Routes.HOME,
        Routes.AUTOMATION,
        Routes.TODO,
        Routes.DROPBUY,
        Routes.SETTINGS,
    )
    val selectedTab = when (currentRoute) {
        Routes.AUTOMATION -> MainTab.AUTOMATION
        Routes.TODO -> MainTab.TODO
        Routes.DROPBUY -> MainTab.DROPBUY
        Routes.SETTINGS -> MainTab.SETTINGS
        else -> MainTab.REMINDER
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable(Routes.HOME) {
                ReminderHomeScreen(
                    reminders = remindersState.visibleReminders,
                    onAddReminder = { navController.navigate("reminder_editor") },
                    onOpenManageAll = { navController.navigate(Routes.REMINDERS_LIST) },
                    onOpenCalendar = { navController.navigate(Routes.REMINDERS_CALENDAR) },
                    onSelectReminder = { item, index ->
                        navController.navigate("reminder_detail/${item.id}/$index")
                    },
                    onDeleteReminder = { id ->
                        remindersVm.deleteReminder(id)
                        sessionVm.showToast("Reminder deleted.")
                    },
                )
            }

            composable(Routes.REMINDERS_LIST) {
                RemindersListScreen(
                    reminders = remindersState.allReminders,
                    onBack = { navController.popBackStack() },
                    onAddReminder = { navController.navigate("reminder_editor") },
                    onEditReminder = { item -> navController.navigate("reminder_editor?id=${item.id}") },
                    onToggleEnabled = { id, enabled ->
                        remindersVm.setReminderEnabled(id, enabled)
                        sessionVm.showToast(if (enabled) "Reminder enabled." else "Reminder paused.")
                    },
                    onDeleteReminder = { id ->
                        remindersVm.deleteReminder(id)
                        sessionVm.showToast("Reminder deleted.")
                    },
                )
            }

            composable(Routes.REMINDERS_CALENDAR) {
                RemindersCalendarScreen(
                    reminders = remindersState.allReminders,
                    automations = remindersState.automations,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(
                route = Routes.REMINDER_DETAIL,
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType },
                    navArgument("index") { type = NavType.IntType },
                ),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                val idx = entry.arguments?.getInt("index") ?: 0
                val item = remindersState.allReminders.find { it.id == id }
                if (item != null) {
                    ReminderDetailScreen(
                        item = item,
                        index = idx,
                        onBack = { navController.popBackStack() },
                        onEdit = { navController.navigate("reminder_editor?id=${item.id}") },
                        onDelete = {
                            remindersVm.deleteReminder(item.id)
                            sessionVm.showToast("Reminder deleted.")
                            navController.popBackStack()
                        },
                    )
                }
            }

            composable(
                route = Routes.REMINDER_EDITOR,
                arguments = listOf(navArgument("id") { nullable = true; defaultValue = null }),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                val existing = remindersState.allReminders.find { it.id == id }
                ReminderEditorScreen(
                    existingItem = existing,
                    onBack = { navController.popBackStack() },
                    onSave = { saved ->
                        remindersVm.saveReminder(saved)
                        sessionVm.showToast(if (existing == null) "Reminder added." else "Reminder saved.")
                        navController.popBackStack(Routes.HOME, inclusive = false)
                    },
                    onToast = sessionVm::showToast,
                )
            }

            composable(Routes.AUTOMATION) {
                AutomationHubScreen(
                    defaultCity = automationState.weatherSettings.city,
                    weatherSnapshot = automationState.weatherSnapshot,
                    onRefreshSnapshot = automationVm::refreshSnapshot,
                    onOpenSetup = { cat -> navController.navigate("automation_category/${cat.key}") },
                    onOpenWeather = { navController.navigate(Routes.WEATHER_REPORT) },
                )
            }

            composable(
                route = Routes.AUTOMATION_CATEGORY,
                arguments = listOf(navArgument("category") { type = NavType.StringType }),
            ) { entry ->
                val catKey = entry.arguments?.getString("category") ?: "auto"
                val category = AutomationCategory.entries.find { it.key == catKey } ?: AutomationCategory.AUTO
                AutomationCategoryScreen(
                    category = category,
                    automations = automationState.automations,
                    onBack = { navController.popBackStack() },
                    onAddItem = { navController.navigate("automation_item_editor/${category.key}") },
                    onEditItem = { item -> navController.navigate("automation_item_editor/${category.key}?id=${item.id}") },
                    onToggleItem = { itemId, enabled ->
                        automationVm.setAutomationEnabled(itemId, enabled)
                        sessionVm.showToast(if (enabled) "Automation enabled." else "Automation paused.")
                    },
                    onDeleteItem = { id ->
                        automationVm.deleteAutomation(id)
                        sessionVm.showToast("Reminder deleted.")
                    },
                )
            }

            composable(
                route = Routes.AUTOMATION_ITEM_EDITOR,
                arguments = listOf(
                    navArgument("category") { type = NavType.StringType },
                    navArgument("id") { nullable = true; defaultValue = null },
                ),
            ) { entry ->
                val catKey = entry.arguments?.getString("category") ?: "auto"
                val category = AutomationCategory.entries.find { it.key == catKey } ?: AutomationCategory.AUTO
                val id = entry.arguments?.getString("id")
                val existing = automationState.automations.find { it.id == id }
                AutomationItemEditorScreen(
                    category = category,
                    existingItem = existing,
                    onBack = { navController.popBackStack() },
                    onSave = { item ->
                        automationVm.saveAutomation(item)
                        sessionVm.showToast("Daily automation saved.")
                        navController.popBackStack()
                    },
                    onDelete = { deleteId ->
                        automationVm.deleteAutomation(deleteId)
                        sessionVm.showToast("Reminder deleted.")
                        navController.popBackStack()
                    },
                    onToast = sessionVm::showToast,
                )
            }

            composable(Routes.WEATHER_REPORT) {
                WeatherReportScreen(
                    weatherSettings = weatherState.weatherSettings,
                    detailedWeather = weatherState.detailedWeather,
                    isLoading = weatherState.isWeatherLoading,
                    errorMessage = weatherState.weatherError,
                    weatherAutomations = weatherState.automations.filter { it.type == AutomationType.WEATHER },
                    isOnline = weatherState.isOnline,
                    hasLocationPermission = { weatherVm.hasLocationPermission() },
                    onRefreshWeather = weatherVm::loadDetailedWeather,
                    onDetectCity = { weatherVm.detectCity() },
                    onBack = { navController.popBackStack() },
                    onSaveWeather = { weatherVm.saveWeatherSettings(it) },
                    onOpenAddWeather = { navController.navigate("add_weather") },
                    onEditWeatherAutomation = { item -> navController.navigate("add_weather?id=${item.id}") },
                    onToggleWeatherAutomation = { itemId, enabled ->
                        weatherVm.setWeatherAutomationEnabled(itemId, enabled)
                        sessionVm.showToast(if (enabled) "Weather alert enabled." else "Weather alert paused.")
                    },
                    onDeleteWeatherAutomation = { deleteId ->
                        weatherVm.deleteWeatherAutomation(deleteId)
                        sessionVm.showToast("Weather alert deleted.")
                    },
                    onToast = sessionVm::showToast,
                )
            }

            composable(
                route = Routes.ADD_WEATHER,
                arguments = listOf(navArgument("id") { nullable = true; defaultValue = null }),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                val existing = weatherState.automations.find { it.id == id }
                AddWeatherScreen(
                    defaultCity = weatherState.weatherSettings.city,
                    existingItem = existing,
                    onBack = { navController.popBackStack() },
                    onSave = { item, resolvedCity ->
                        weatherVm.saveWeatherAutomation(item, resolvedCity)
                        sessionVm.showToast("Weather added for $resolvedCity.")
                        navController.popBackStack()
                    },
                    onDelete = { deleteId ->
                        weatherVm.deleteWeatherAutomation(deleteId)
                        sessionVm.showToast("Weather alert deleted.")
                        navController.popBackStack()
                    },
                    onToast = sessionVm::showToast,
                )
            }

            composable(Routes.TODO) {
                TodoListScreen(
                    todos = todoState.todos,
                    onOpenAddTodo = { navController.navigate("todo_editor") },
                    onOpenCalendar = { navController.navigate(Routes.TODO_CALENDAR) },
                    onOpenProgress = { navController.navigate(Routes.TODO_PROGRESS) },
                    onCompleteTodo = { todoVm.markTodoCompleted(it) },
                    onMarkMissed = { todoVm.markTodoMissed(it) },
                    onEditTodo = { item -> navController.navigate("todo_editor?id=${item.id}") },
                    onDeleteTodo = { todoVm.deleteTodo(it) },
                    onToast = sessionVm::showToast,
                )
            }

            composable(
                route = Routes.TODO_EDITOR,
                arguments = listOf(navArgument("id") { nullable = true; defaultValue = null }),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                val existing = todoState.todos.find { it.id == id }
                TodoEditorScreen(
                    existingItem = existing,
                    onBack = { navController.popBackStack() },
                    onSave = { title, dueAt, hasScheduledTime ->
                        if (existing == null) {
                            todoVm.addTodo(title, dueAt, hasScheduledTime)
                            sessionVm.showToast("Task added.")
                        } else {
                            todoVm.updateTodo(existing.id, title, dueAt, hasScheduledTime)
                            sessionVm.showToast("Task updated.")
                        }
                        navController.popBackStack()
                    },
                    onDelete = { deleteId ->
                        todoVm.deleteTodo(deleteId)
                        sessionVm.showToast("Task deleted.")
                        navController.popBackStack()
                    },
                    onToast = sessionVm::showToast,
                )
            }

            composable(Routes.TODO_CALENDAR) {
                TodoCalendarScreen(todos = todoState.todos, onBack = { navController.popBackStack() })
            }

            composable(Routes.TODO_PROGRESS) {
                TodoProgressScreen(summary = todoState.progressSummary, onBack = { navController.popBackStack() })
            }

            composable(Routes.DROPBUY) {
                DropbuyScreen(
                    uiState = dropbuyState,
                    onAddProduct = {
                        dropbuyVm.clearExtractState()
                        navController.navigate("dropbuy_editor")
                    },
                    onOpenDetail = { product ->
                        navController.navigate("dropbuy_detail/${product.id}")
                    },
                    onRefreshAll = {
                        dropbuyVm.checkAllPrices(sessionVm::showToast)
                    },
                    onDeleteProduct = { id ->
                        dropbuyVm.deleteProduct(id)
                        sessionVm.showToast("Tracked product removed.")
                    },
                )
            }

            composable(
                route = Routes.DROPBUY_EDITOR,
                arguments = listOf(navArgument("id") { nullable = true; defaultValue = null }),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                val existing = dropbuyState.items.find { it.product.id == id }?.product
                DropbuyEditorScreen(
                    existingProduct = existing,
                    isExtracting = dropbuyState.isExtracting,
                    extractError = dropbuyState.extractError,
                    onExtractUrl = dropbuyVm::extractFromUrl,
                    onBack = { navController.popBackStack() },
                    onSave = { product ->
                        dropbuyVm.saveProduct(product) {
                            sessionVm.showToast(if (existing == null) "Dropbuy tracking started." else "Product updated.")
                            navController.popBackStack()
                        }
                    },
                    onToast = sessionVm::showToast,
                )
            }

            composable(
                route = Routes.DROPBUY_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val id = entry.arguments?.getString("id")
                val item = dropbuyState.items.find { it.product.id == id }
                if (item != null) {
                    DropbuyDetailScreen(
                        item = item,
                        isCheckingPrice = dropbuyState.checkingProductId == item.product.id,
                        loadThumbnail = { url -> dropbuyVm.loadProductBitmap(url) },
                        onBack = { navController.popBackStack() },
                        onEdit = {
                            dropbuyVm.clearExtractState()
                            navController.navigate("dropbuy_editor?id=${item.product.id}")
                        },
                        onDelete = {
                            dropbuyVm.deleteProduct(item.product.id)
                            sessionVm.showToast("Product deleted.")
                            navController.popBackStack()
                        },
                        onToggleMonitoring = { enabled ->
                            dropbuyVm.setMonitoringEnabled(item.product.id, enabled)
                            sessionVm.showToast(if (enabled) "Price alerts enabled." else "Price alerts paused.")
                        },
                        onCheckPriceNow = {
                            dropbuyVm.checkPriceNow(item.product.id, sessionVm::showToast)
                        },
                        onRecordManualPrice = { newPrice ->
                            dropbuyVm.recordManualPrice(item.product.id, newPrice, onMessage = sessionVm::showToast)
                        },
                        onToast = sessionVm::showToast,
                    )
                }
            }

            composable(Routes.SETTINGS) {
                SettingsHomeScreen(
                    userAccount = settingsState.userAccount,
                    profilePhotoPath = settingsState.profilePhotoPath,
                    onSaveProfilePhoto = { uri ->
                        settingsVm.saveProfilePhoto(uri) { ok ->
                            sessionVm.showToast(
                                if (ok) "Profile photo updated." else "Could not load selected image."
                            )
                        }
                    },
                    onClearProfilePhoto = {
                        settingsVm.clearProfilePhoto()
                        sessionVm.showToast("Profile photo removed.")
                    },
                    onUpdateIdentity = settingsVm::updateProfileIdentity,
                    onOpenVoiceSettings = { navController.navigate(Routes.SETTINGS_VOICE) },
                    onOpenFaq = { navController.navigate(Routes.SETTINGS_FAQ) },
                    onOpenPermissions = { navController.navigate(Routes.SETTINGS_PERMISSIONS) },
                    onOpenFeedbackIssues = { navController.navigate(Routes.SETTINGS_FEEDBACK) },
                    onOpenPrivacyPolicy = { navController.navigate(Routes.SETTINGS_POLICY) },
                    onOpenWeatherSettings = { navController.navigate(Routes.SETTINGS_WEATHER) },
                    onOpenGeneralSettings = { navController.navigate(Routes.SETTINGS_GENERAL) },
                    onTestCall = sessionVm::triggerIncomingCall,
                    onToast = sessionVm::showToast,
                )
            }

            composable(Routes.SETTINGS_GENERAL) {
                GeneralSettingsSubScreen(
                    callingEnabled = settingsState.callingEnabled,
                    weatherEnabled = settingsState.weatherSettings.enabled,
                    onBack = { navController.popBackStack() },
                    onOpenWeather = { navController.navigate(Routes.SETTINGS_WEATHER) },
                    onOpenCalling = { navController.navigate(Routes.SETTINGS_CALLING) },
                    onOpenVoice = { navController.navigate(Routes.SETTINGS_VOICE) },
                    onOpenFaq = { navController.navigate(Routes.SETTINGS_FAQ) },
                    onOpenPolicy = { navController.navigate(Routes.SETTINGS_POLICY) },
                )
            }

            composable(Routes.SETTINGS_WEATHER) {
                WeatherSettingsSubScreen(
                    settings = settingsState.weatherSettings,
                    hasLocationPermission = settingsState.permissionStatus.locationGranted,
                    onDetectCity = { settingsVm.detectCity() },
                    onBack = { navController.popBackStack() },
                    onSave = settingsVm::saveWeatherSettings,
                    onTestWeatherCall = { city ->
                        settingsVm.triggerLiveWeatherTestCall(
                            city = city,
                            onError = sessionVm::showToast,
                            onLaunchCall = sessionVm::triggerIncomingCall,
                        )
                    },
                    onToast = sessionVm::showToast,
                )
            }

            composable(Routes.SETTINGS_VOICE) {
                VoiceSettingsSubScreen(
                    voiceSettings = settingsState.voiceSettings,
                    availableVoices = settingsState.availableVoices,
                    ttsState = settingsState.ttsState,
                    onBack = { navController.popBackStack() },
                    onSelectVoice = settingsVm::selectVoice,
                    onPreview = { text, voiceName ->
                        settingsVm.previewVoice(text, voiceName, onError = sessionVm::showToast)
                    },
                )
            }

            composable(Routes.SETTINGS_CALLING) {
                CallingSetupSubScreen(
                    callingEnabled = settingsState.callingEnabled,
                    permissionStatus = settingsState.permissionStatus,
                    onToggle = settingsVm::setCallingEnabled,
                    onRefreshPermissions = settingsVm::refreshPermissions,
                    onExactAlarmSettingsIntent = settingsVm::exactAlarmSettingsIntent,
                    onFullScreenSettingsIntent = settingsVm::fullScreenSettingsIntent,
                    onTestIncomingCall = {
                        sessionVm.triggerIncomingCall(
                            IncomingCallPayload(
                                id = "test-calling-setup",
                                title = "Sample Voice Reminder",
                                spokenMessage = "This is a test voice reminder from ReminDO Voice Setup.",
                                isReminder = false,
                            )
                        )
                    },
                    onBack = { navController.popBackStack() },
                    onToast = sessionVm::showToast,
                )
            }

            composable(Routes.SETTINGS_PERMISSIONS) {
                PermissionsScreen(
                    permissionStatus = settingsState.permissionStatus,
                    callingEnabled = settingsState.callingEnabled,
                    onBack = { navController.popBackStack() },
                    onRefreshPermissions = settingsVm::refreshPermissions,
                    onExactAlarmSettingsIntent = settingsVm::exactAlarmSettingsIntent,
                    onFullScreenSettingsIntent = settingsVm::fullScreenSettingsIntent,
                    onToggleCallingAccount = settingsVm::setCallingEnabled,
                    onToast = sessionVm::showToast,
                )
            }

            composable(Routes.SETTINGS_POLICY) {
                PrivacyPolicyScreen(
                    onBack = { navController.popBackStack() },
                    onOpenFeedbackIssues = { navController.navigate(Routes.SETTINGS_FEEDBACK) },
                )
            }

            composable(Routes.SETTINGS_FAQ) {
                FaqScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.SETTINGS_FEEDBACK) {
                FeedbackIssuesScreen(
                    reports = feedbackReports,
                    onBack = { navController.popBackStack() },
                    onSubmitReport = feedbackVm::submitReport,
                    onToast = sessionVm::showToast,
                )
            }
        }

        if (showBottomNav) {
            RemindoBottomNav(
                selectedTab = selectedTab,
                onSelectTab = { tab ->
                    val target = when (tab) {
                        MainTab.REMINDER -> Routes.HOME
                        MainTab.AUTOMATION -> Routes.AUTOMATION
                        MainTab.TODO -> Routes.TODO
                        MainTab.DROPBUY -> Routes.DROPBUY
                        MainTab.SETTINGS -> Routes.SETTINGS
                    }
                    if (currentRoute != target) {
                        navController.navigate(target) {
                            popUpTo(Routes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (showBottomNav) 86.dp else 16.dp),
        )
    }
}
